package com.icb.identity_edge.gateway.domain.route.predicate.type.ui;

import com.icb.identity_edge.gateway.domain.route.predicate.type.PredicateTypeService;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Predicate types page: an action bar (Add, Edit, Delete, Refresh) above a {@link PredicateTypeGrid}. Add opens an empty
 * {@link PredicateTypeForm}; Edit and Delete work on the item selected in the grid, by its id. Every change is sent to the
 * gateway through {@link PredicateTypeService}.
 */
@PermitAll
@Route("gateway/predicate-types")
@PageTitle("Predicate types (gateway) · Identity Edge")
@Menu(order = 5, icon = "vaadin:split", title = "Predicate types")
class PredicateTypeView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(PredicateTypeView.class);

    private final PredicateTypeService service;
    private final PredicateTypeGrid grid = new PredicateTypeGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());

    PredicateTypeView(PredicateTypeService service) {
        this.service = service;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> {
            grid.select(event.getItem());
            editSelected();
        });

        setSizeFull();
        CrudUi.listPage(this, "Predicate types", "Predicate types that decide which requests a gateway route matches.", createActionBar(), grid,
                "type", "types");
        refresh();
    }

    /** The CRUD panel above the grid. Edit and Delete are enabled only while an item is selected. */
    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by name or description");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("20em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
        search.setAutocomplete(Autocomplete.OFF);

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, search, refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    private void updateActionBar() {
        boolean selected = selectedItem().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private Optional<PredicateTypeResponse> selectedItem() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load predicate types", () -> {
            grid.setItems(
                Objects.requireNonNullElse(service.findAll().collectList().block(), List.of()));
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected item by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedItem().ifPresent(selected ->
                call("load predicate type", () -> openForm(
                        Objects.requireNonNull(service.findById(selected.id()).block())), () -> { }));
    }

    private void deleteSelected() {
        selectedItem().ifPresent(item -> {
            var confirm = CrudUi.confirmDialog("Delete predicate type " + item.name() + "?",
                    "It will be deleted on the gateway.",
                    "Delete", event -> call("delete predicate type", () -> {
                        service.delete(item.id()).block();
                        refresh();
                        showSuccess("Predicate type " + item.name() + " deleted");
                    }, () -> { }));
            confirm.open();
        });
    }

    /** Opens the form for a new item ({@code item} is {@code null}) or for editing {@code item}. */
    private void openForm(@Nullable PredicateTypeResponse item) {
        var form = new PredicateTypeForm();
        form.setItem(item);

        var dialog = new Dialog(item == null ? "New predicate type" : "Edit predicate type " + item.name());
        CrudUi.styleDialog(dialog, "vaadin:split", item == null ? "Create a new type."
                : "Change the details of this type.");
        dialog.add(form);

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request -> call("save predicate type", () -> {
            if (item == null) {
                service.create(request).block();
            } else {
                service.update(item.id(), request).block();
            }
            dialog.close();
            refresh();
            showSuccess("Predicate type " + request.name() + " saved");
        }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.formDialogKeys(dialog, save, cancel);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /** Runs a call to the gateway; on failure shows an error notification and runs {@code onError}. */
    private void call(String action, Runnable call, Runnable onError) {
        try {
            call.run();
        } catch (RestClientException e) {
            log.warn("Failed to {}", action, e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (gateway not reachable)";
            Notification.show("Could not " + action + detail, 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.ERROR);
            onError.run();
        }
    }

    private static void showSuccess(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.SUCCESS);
    }
}
