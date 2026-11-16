package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * A list that belongs to one parent item (e.g. the roles of a user, the scopes of a client or the filters of a route),
 * at {@code <route>/{parentId}}. The parent id arrives through {@link HasUrlParameter}.
 * <p>
 * Same CRUD layout as the main pages: a title with a back button, an action bar (Add, Edit, Delete, search, Refresh)
 * and a grid. Edit and Delete work on the item selected in the grid; double-clicking a row also opens it for editing.
 * Such pages are not in the side menu because they need a parent; they are opened from link columns of the parent's
 * grid.
 *
 * @param <T> the item (response) type
 * @param <Q> the request type sent to create or update an item
 */
public abstract class ChildListView<T, Q> extends VerticalLayout implements HasUrlParameter<Long>, HasDynamicTitle {

    private static final Logger log = LoggerFactory.getLogger(ChildListView.class);

    private final Grid<T> grid;
    private final HorizontalLayout header = new HorizontalLayout();
    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());
    private final Span count = new Span();
    private final TextField search = new TextField();

    private Long parentId = 0L;
    private String title = "";
    private String searchText = "";

    protected ChildListView(Grid<T> grid) {
        this.grid = grid;

        header.setWidthFull();
        header.setDefaultVerticalComponentAlignment(Alignment.START);

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        search.setPlaceholder("Search");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> search(e.getValue()));
        search.setWidth("20em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
        search.setAutocomplete(Autocomplete.OFF);

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, search, refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        CrudUi.styleToolbar(actionBar, grid);

        grid.setSizeFull();
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.setEmptyStateText("No " + itemsLabel().toLowerCase(Locale.ROOT) + " found");
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> openForm(event.getItem()));
        CrudUi.styleGrid(grid);
        CrudUi.bindCount(grid, count, itemLabel(), itemsLabel().toLowerCase(Locale.ROOT));
        var gridCard = CrudUi.gridCard(actionBar, grid);

        addClassName("crud-view");
        setSizeFull();
        add(header, gridCard);
        setFlexGrow(1, gridCard);
        updateActionBar();
    }

    /** Plural label, e.g. {@code Scopes}. */
    protected abstract String itemsLabel();

    /** Singular label, e.g. {@code scope}. */
    protected abstract String itemLabel();

    /** Singular label of the parent, e.g. {@code client}; used when its name cannot be loaded. */
    protected abstract String parentLabel();

    /** The parent's display name; may call the server. {@code null} when there is no way to load it. */
    protected abstract @Nullable String parentName(Long parentId);

    /** Text of the back button, e.g. {@code Back to clients}. */
    protected abstract String backLabel();

    /** Route the back button opens, or {@code null} to go back in the browser history. */
    protected abstract @Nullable String backRoute();

    protected abstract List<T> findAll(Long parentId);

    protected abstract void create(Long parentId, Q request);

    protected abstract void update(Long parentId, Long id, Q request);

    protected abstract void delete(Long parentId, Long id);

    protected abstract Long idOf(T item);

    /** Text the search box matches against. */
    protected abstract String searchText(T item);

    /** Short description of an item for the delete confirmation, e.g. the role code; defaults to its search text. */
    protected String describe(T item) {
        return searchText(item).strip();
    }

    /** Icon of the form dialog, a Vaadin icon name such as {@code vaadin:list}. */
    protected String icon() {
        return "vaadin:list";
    }

    /** A new, empty form; may call the server (e.g. to fill a combo box). */
    protected abstract ChildForm<T, Q> createForm();

    @Override
    public void setParameter(BeforeEvent event, Long parentId) {
        this.parentId = parentId;
        @Nullable String name;
        try {
            name = parentName(parentId);
        } catch (RuntimeException e) {
            // Unknown id, server not reachable, or no endpoint: still show the page, titled with the id.
            name = null;
        }
        title = itemsLabel() + " of " + (name == null ? parentLabel() + " #" + parentId : name);

        var back = new Button(backLabel(), VaadinIcon.ARROW_LEFT.create(), e -> getUI().ifPresent(ui -> {
            String route = backRoute();
            if (route == null) {
                ui.getPage().getHistory().back();
            } else {
                ui.navigate(route);
            }
        }));

        var heading = CrudUi.pageHeader(getClass(), title, count,
                capitalized(itemsLabel().toLowerCase(Locale.ROOT)) + " that belong to "
                + (name == null ? "this " + parentLabel() : parentLabel() + " " + name) + ".", back);
        header.removeAll();
        header.add(heading);
        header.setFlexGrow(1, heading);
        // The view is reused when only the parent id changes; start that parent's list without a search.
        search.clear();
        searchText = "";
        refresh();
    }

    @Override
    public String getPageTitle() {
        return title + " · Identity Edge";
    }

    private void updateActionBar() {
        boolean selected = selectedItem().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private Optional<T> selectedItem() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load " + itemsLabel().toLowerCase(Locale.ROOT), () -> {
            setItems(findAll(parentId));
            CrudUi.loadSucceeded(grid);
        }, () -> {
            setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    private void setItems(Collection<T> items) {
        grid.setItems(items).setFilter(item -> searchText.isEmpty()
                || searchText(item).toLowerCase(Locale.ROOT).contains(searchText));
    }

    private void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected item that is filtered out must not stay the target of Edit or Delete.
        grid.deselectAll();
        grid.getListDataView().refreshAll();
    }

    private void editSelected() {
        selectedItem().ifPresent(this::openForm);
    }

    private void deleteSelected() {
        selectedItem().ifPresent(item -> {
            String description = describe(item);
            var confirm = CrudUi.confirmDialog("Delete " + itemLabel() + "?",
                    (description.isEmpty() ? "The " + itemLabel() : "\"" + description + "\"")
                            + " will be removed from this " + parentLabel() + ".",
                    "Delete", event -> call("delete " + itemLabel(), () -> {
                        delete(parentId, idOf(item));
                        refresh();
                        showSuccess(capitalized(itemLabel()) + " deleted");
                    }, () -> { }));
            confirm.open();
        });
    }

    private void openForm(@Nullable T item) {
        call("open " + itemLabel(), () -> openForm(item, createForm()), () -> { });
    }

    private void openForm(@Nullable T item, ChildForm<T, Q> form) {
        form.setItem(item);

        var dialog = new Dialog(item == null ? "Add " + itemLabel() : "Edit " + itemLabel());
        CrudUi.styleDialog(dialog, icon(), item == null
                ? "Add a " + itemLabel() + " to this " + parentLabel() + "."
                : "Change this " + itemLabel() + " of the " + parentLabel() + ".");
        dialog.add(form.component());

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request ->
                call("save " + itemLabel(), () -> {
                    if (item == null) {
                        create(parentId, request);
                    } else {
                        update(parentId, idOf(item), request);
                    }
                    dialog.close();
                    refresh();
                    showSuccess(capitalized(itemLabel()) + " saved");
                }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.formDialogKeys(dialog, save, cancel);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /** Runs a call to the backend; on failure shows an error notification and runs {@code onError}. */
    private void call(String action, Runnable call, Runnable onError) {
        try {
            call.run();
        } catch (RestClientException e) {
            log.warn("Failed to {} ({} {})", action, parentLabel(), parentId, e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (server not reachable)";
            Notification.show("Could not " + action + detail, 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.ERROR);
            onError.run();
        }
    }

    private static void showSuccess(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.SUCCESS);
    }

    private static String capitalized(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /** Joins the non-null {@code parts} with spaces, for {@link #searchText}. */
    protected static String text(@Nullable Object... parts) {
        return Arrays.stream(parts).filter(Objects::nonNull).map(String::valueOf).collect(Collectors.joining(" "));
    }
}
