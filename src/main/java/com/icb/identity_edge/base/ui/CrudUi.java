package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.KeyModifier;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ItemCountChangeEvent;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.HasValueChangeMode;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.function.SerializableRunnable;
import org.jspecify.annotations.Nullable;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Building blocks shared by the CRUD pages (list view + form dialog), so they all look the same. Styles are in
 * styles.css ({@code .crud-*}, {@code .code-pill}, {@code .method-pill}).
 */
public final class CrudUi {

    private static final String EMPTY_STATE = "crud-empty-state";
    private static final String COUNT_UPDATER = "crud-count-updater";
    private static final String LAST_ERROR = "crud-last-error";

    /** Class name that puts a toolbar component (e.g. a More menu) on the row-action segment. */
    public static final String ROW_ACTION = "crud-row-action";

    private CrudUi() {
    }

    /**
     * Page header of the page {@code view} (a class with {@code @Route}): the page's menu icon on a tile; next to it
     * the breadcrumb from the menu (e.g. Authorization server › Access control), the title with a count badge
     * ({@code count}, whose text the page keeps up to date) and a one-line description; {@code actions} (e.g. a Back
     * button) on the right.
     */
    public static Component pageHeader(Class<?> view, String title, Span count, String description,
                                       Component... actions) {
        Route route = view.getAnnotation(Route.class);
        String path = route == null ? "" : route.value();

        var icon = new Div(new Icon(Objects.requireNonNullElse(MainLayout.menuIcon(path), "vaadin:list")));
        icon.addClassName("crud-header-icon");

        var heading = new H1(title);
        count.addClassName("crud-count");
        var titleRow = new HorizontalLayout(heading, count);
        titleRow.addClassName("crud-title-row");
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);

        var text = new Paragraph(description);
        text.addClassName("crud-description");

        var textColumn = new VerticalLayout(breadcrumb(path), titleRow, text);
        textColumn.addClassName("crud-header-text");
        textColumn.setPadding(false);
        textColumn.setSpacing(false);

        var header = new HorizontalLayout(icon, textColumn);
        header.addClassNames("crud-header", "view-title");
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(textColumn);
        if (actions.length > 0) {
            var actionBox = new HorizontalLayout(actions);
            actionBox.addClassName("crud-header-actions");
            actionBox.setAlignItems(FlexComponent.Alignment.CENTER);
            header.add(actionBox);
        }
        return header;
    }

    /** Breadcrumb links ("Authorization server › Access control"); groups are plain text. */
    private static Component breadcrumb(String path) {
        var trail = new HorizontalLayout();
        trail.addClassName("crud-breadcrumb");
        trail.setAlignItems(FlexComponent.Alignment.CENTER);
        trail.setSpacing(false);
        for (MainLayout.Crumb crumb : MainLayout.breadcrumb(path)) {
            if (trail.getComponentCount() > 0) {
                var separator = VaadinIcon.ANGLE_RIGHT.create();
                separator.addClassName("crud-breadcrumb-separator");
                trail.add(separator);
            }
            trail.add(crumb.target() == null ? new Span(crumb.label()) : new RouterLink(crumb.label(), crumb.target()));
        }
        trail.setVisible(trail.getComponentCount() > 0);
        return trail;
    }

    /** Count badge text: "12 roles", or "3 of 12" while a search hides some. */
    public static String countText(int shown, int total, String singular, String plural) {
        return shown == total ? total + " " + (total == 1 ? singular : plural) : shown + " of " + total;
    }

    /**
     * Puts {@code components} on a card that fills the remaining height: usually the toolbar on top and the grid
     * below it, which takes the rest of the card.
     */
    public static Div gridCard(Component... components) {
        var card = new Div();
        for (Component component : components) {
            // The column filter's bar of active filters sits right above its grid.
            if (ComponentUtil.getData(component, GridFilter.class) instanceof GridFilter<?> filter) {
                card.add(filter.bar());
            }
            card.add(component);
        }
        card.addClassNames("crud-card", "crud-grid-card");
        return card;
    }

    /** Form dialog header: an icon tile, the title and a short explanation. */
    public static Component dialogHeader(VaadinIcon icon, String title, String subtitle) {
        return dialogHeader(icon.create(), title, subtitle);
    }

    /** Live preview box at the top of a form: a "Preview" label followed by {@code content}. */
    public static void fillPreview(Div preview, Component... content) {
        var label = new Span("Preview");
        label.addClassName("crud-form-preview-label");
        preview.removeAll();
        preview.add(label);
        preview.add(content);
    }

    /** A code value (role code etc.) as a monospace pill; a dashed placeholder when blank. */
    public static Span codePill(@Nullable String code, String placeholder) {
        boolean blank = code == null || code.isBlank();
        var pill = new Span(blank ? placeholder : code);
        pill.addClassName("code-pill");
        pill.setClassName("code-pill-empty", blank);
        return pill;
    }

    /** An HTTP method as a coloured pill: GET green, POST blue, PUT orange, PATCH purple, DELETE red. */
    public static Span methodPill(@Nullable String method) {
        String value = method == null || method.isBlank() ? "ANY" : method.strip().toUpperCase(Locale.ROOT);
        var pill = new Span(value);
        pill.addClassNames("method-pill", "method-" + value.toLowerCase(Locale.ROOT));
        return pill;
    }

    /**
     * Lays out a list page in the common design: the header (title, count badge, description), {@code actionBar} on a
     * the top of a card and {@code grid} below it, the card filling the rest of the page. The count badge follows the grid's item
     * count, e.g. "12 scopes", or "3 of 12" while a search hides some.
     */
    public static void listPage(VerticalLayout view, String title, String description, Component actionBar,
                                Grid<?> grid, String singular, String plural) {
        var count = new Span();
        bindCount(grid, count, singular, plural);

        view.addClassName("crud-view");
        styleToolbar(actionBar, grid);
        styleGrid(grid);
        var card = gridCard(actionBar, grid);
        view.add(pageHeader(view.getClass(), title, count, description), card);
        view.setFlexGrow(1, card);
    }

    /** Keeps {@code count} showing the grid's item count, e.g. "12 scopes", or "3 of 12" while a search hides some. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void bindCount(Grid<?> grid, Span count, String singular, String plural) {
        count.setText(countText(0, 0, singular, plural));
        ComponentUtil.addListener(grid, ItemCountChangeEvent.class, (ComponentEventListener) event ->
                count.setText(countText(((ItemCountChangeEvent<?>) event).getItemCount(), totalCount(grid),
                        singular, plural)));
        // The event only fires when the shown count changes; after a reload the total may have changed alone.
        ComponentUtil.setData(grid, COUNT_UPDATER, (SerializableRunnable) () ->
                count.setText(countText(shownCount(grid), totalCount(grid), singular, plural)));
    }

    /** Number of items the grid shows (after the search filter), or 0 when it has no in-memory items. */
    private static int shownCount(Grid<?> grid) {
        return grid.getDataProvider() instanceof ListDataProvider<?> ? grid.getListDataView().getItemCount() : 0;
    }

    /** Styles an action bar as the toolbar at the top of the grid card; it wraps on narrow screens. */
    public static <T> void styleToolbar(Component actionBar, Grid<T> grid) {
        actionBar.getElement().getClassList().add("crud-toolbar");
        if (actionBar instanceof FlexLayout flex) {
            flex.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        } else if (actionBar instanceof HorizontalLayout layout) {
            layout.setWrap(true);
            groupRowActions(layout, grid);
            addColumnFilter(layout, grid);
        }
    }

    /**
     * Adds the column filter ({@link GridFilter}) for {@code grid}: its Filter button right before the toolbar's
     * search box (or at the end), its bar of active filters above the grid ({@link #gridCard}).
     */
    private static <T> void addColumnFilter(HorizontalLayout toolbar, Grid<T> grid) {
        var filter = new GridFilter<>(grid);
        ComponentUtil.setData(grid, GridFilter.class, filter);
        toolbar.getChildren().filter(TextField.class::isInstance).findFirst().ifPresentOrElse(
                search -> toolbar.addComponentAtIndex(toolbar.indexOf(search), filter.button()),
                () -> toolbar.add(filter.button()));
    }

    /**
     * Moves the row actions of a toolbar (its buttons with text, other than the primary Add button) onto one segment,
     * led by a hint that reads "Select a row" until a row is selected and "1 selected" after; the segment is tinted
     * while a row is selected. Icon-only buttons (Reload) stay where they are.
     */
    private static <T> void groupRowActions(HorizontalLayout toolbar, Grid<T> grid) {
        // Buttons with text other than the primary one, and anything marked as a row action (e.g. a More menu).
        List<Component> rowActions = toolbar.getChildren()
                .filter(child -> child instanceof Button button
                        ? !button.getText().isBlank()
                        && !button.getThemeNames().contains(ButtonVariant.PRIMARY.getVariantName())
                        : child.getElement().getClassList().contains(ROW_ACTION))
                .toList();
        if (rowActions.isEmpty()) {
            return;
        }
        int position = toolbar.indexOf(rowActions.getFirst());
        var hint = new Span();
        hint.addClassName("crud-toolbar-hint");
        var segment = new HorizontalLayout(hint);
        segment.addClassName("crud-toolbar-actions");
        segment.setAlignItems(FlexComponent.Alignment.CENTER);
        segment.setSpacing(false);
        rowActions.forEach(action -> {
            if (action instanceof Button button) {
                button.addThemeVariants(ButtonVariant.TERTIARY);
            }
            segment.add(action);
        });
        toolbar.addComponentAtIndex(position, segment);

        Runnable update = () -> {
            boolean selected = !grid.getSelectedItems().isEmpty();
            hint.setText(selected ? grid.getSelectedItems().size() + " selected" : "Select a row");
            segment.setClassName("crud-toolbar-actions-active", selected);
        };
        grid.addSelectionListener(event -> update.run());
        update.run();

        // Keyboard, while the grid has focus: Enter edits the selected row, Delete deletes it (through the toolbar's
        // Edit and Delete buttons, so they apply only when those are enabled).
        rowActions.stream().filter(Button.class::isInstance).map(Button.class::cast).forEach(button -> {
            Key key = "Edit".equals(button.getText()) ? Key.ENTER : "Delete".equals(button.getText()) ? Key.DELETE : null;
            if (key != null) {
                Shortcuts.addShortcutListener(grid, () -> {
                    if (button.isEnabled() && !grid.getSelectedItems().isEmpty()) {
                        button.click();
                    }
                }, key).listenOn(grid);
            }
        });
    }

    /**
     * Common grid look: no outer border (the card has one), row hover and selection in the accent colour, small
     * uppercase headers (styles.css), resizable columns and an empty-state panel built from the grid's empty-state
     * text. Call it after the columns and the empty-state text are set.
     */
    public static void styleGrid(Grid<?> grid) {
        grid.addClassName("crud-grid");
        grid.addThemeVariants(GridVariant.NO_BORDER);
        grid.getColumns().forEach(column -> column.setResizable(true));
        var empty = emptyState(Objects.requireNonNullElse(grid.getEmptyStateText(), "Nothing here yet"));
        ComponentUtil.setData(grid, EMPTY_STATE, empty);
        grid.setEmptyStateComponent(empty);
    }

    /** Remembers why the last backend call of a page failed, for {@link #loadFailed}. */
    public static void rememberError(Grid<?> grid, Throwable error) {
        ComponentUtil.setData(grid, LAST_ERROR, error);
    }

    /** After the grid's items were loaded: shows the normal empty state again and updates the count badge. */
    public static void loadSucceeded(Grid<?> grid) {
        ComponentUtil.setData(grid, LAST_ERROR, null);
        if (ComponentUtil.getData(grid, EMPTY_STATE) instanceof Component empty) {
            grid.setEmptyStateComponent(empty);
        }
        if (ComponentUtil.getData(grid, GridFilter.class) instanceof GridFilter<?> filter) {
            filter.refresh();
        }
        updateCount(grid);
    }

    /**
     * After loading the grid's items failed (the grid is empty): shows an error panel in the grid instead of "No
     * items found", saying why (from {@link #rememberError}) and with a Retry button that runs {@code retry}.
     */
    public static void loadFailed(Grid<?> grid, Runnable retry) {
        Throwable error = ComponentUtil.getData(grid, LAST_ERROR) instanceof Throwable t ? t : null;
        grid.setEmptyStateComponent(errorState(serverName(grid), error, retry));
        updateCount(grid);
    }

    private static void updateCount(Grid<?> grid) {
        if (ComponentUtil.getData(grid, COUNT_UPDATER) instanceof SerializableRunnable update) {
            update.run();
        }
    }

    /** Error panel of a grid whose items could not be loaded: what went wrong, what to do, and Retry. */
    private static Component errorState(String server, @Nullable Throwable error, Runnable retry) {
        String title;
        String hint;
        if (error instanceof RestClientResponseException response) {
            int status = response.getStatusCode().value();
            if (status == 404) {
                title = "This list is not available";
                hint = "The " + server + " has no endpoint for it (HTTP 404). It may not be implemented there yet.";
            } else if (status == 401 || status == 403) {
                title = "Access denied";
                hint = "The " + server + " refused the request (HTTP " + status + "). Your account may lack the "
                        + "permission, or the session expired: sign in again.";
            } else {
                title = "The " + server + " returned an error";
                hint = "It answered with HTTP " + status + ". Try again; if it persists, check the server's logs.";
            }
        } else {
            title = "The " + server + " can't be reached";
            hint = "It did not answer. Check that it is running and reachable from this console, then retry.";
        }

        var icon = new Div(VaadinIcon.WARNING.create());
        icon.addClassNames("crud-empty-icon", "crud-error-icon");
        var titleText = new Span(title);
        titleText.addClassName("crud-empty-title");
        var hintText = new Span(hint);
        hintText.addClassName("crud-empty-hint");
        var retryButton = new Button("Retry", VaadinIcon.REFRESH.create(), event -> retry.run());
        retryButton.addClassName("crud-error-retry");

        var panel = new VerticalLayout(icon, titleText, hintText, retryButton);
        panel.addClassName("crud-empty");
        panel.setAlignItems(FlexComponent.Alignment.CENTER);
        panel.setSpacing(false);
        return panel;
    }

    /** "API gateway" or "authorization server", from the route of the page the grid is on. */
    private static String serverName(Component component) {
        for (Component current = component; current != null; current = current.getParent().orElse(null)) {
            Route route = current.getClass().getAnnotation(Route.class);
            if (route != null) {
                return route.value().startsWith("gateway") ? "API gateway" : "authorization server";
            }
        }
        return "server";
    }

    /**
     * A confirmation dialog for a destructive action (delete, remove, lock...): a red warning tile, {@code title} and
     * {@code text}, Cancel and a red {@code confirmText} button that closes the dialog and runs {@code onConfirm}.
     * Call {@code open()} on the result.
     */
    public static Dialog confirmDialog(String title, String text, String confirmText,
                                       ComponentEventListener<ClickEvent<Button>> onConfirm) {
        var dialog = new Dialog();
        dialog.addClassNames("crud-dialog", "crud-confirm-dialog");
        dialog.setWidth("28rem");
        dialog.setMaxWidth("100%");

        var icon = new Div(VaadinIcon.WARNING.create());
        icon.addClassNames("crud-dialog-icon", "crud-danger-icon");
        var titleText = new H2(title);
        titleText.addClassName("crud-dialog-title");
        var header = new HorizontalLayout(icon, titleText);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        dialog.getHeader().add(header);

        var body = new Paragraph(text);
        body.addClassName("crud-confirm-text");
        dialog.add(body);

        var cancel = new Button("Cancel", event -> dialog.close());
        var confirm = new Button(confirmText, event -> {
            dialog.close();
            onConfirm.onComponentEvent(event);
        });
        confirm.addThemeVariants(ButtonVariant.PRIMARY, ButtonVariant.ERROR);
        dialog.getFooter().add(cancel, confirm);
        // Keyboard users land on Cancel, the safe choice.
        dialog.addOpenedChangeListener(event -> {
            if (event.isOpened()) {
                cancel.focus();
            }
        });
        return dialog;
    }

    /** Empty-state panel of a grid: an icon, {@code text} (e.g. "No roles found") and a hint. */
    public static Component emptyState(String text) {
        var icon = new Div(VaadinIcon.INBOX.create());
        icon.addClassName("crud-empty-icon");
        var title = new Span(text);
        title.addClassName("crud-empty-title");
        var hint = new Span("Try a different search, reload, or add a new one with the button above.");
        hint.addClassName("crud-empty-hint");

        var panel = new VerticalLayout(icon, title, hint);
        panel.addClassName("crud-empty");
        panel.setAlignItems(FlexComponent.Alignment.CENTER);
        panel.setSpacing(false);
        return panel;
    }

    /** Shows a column's text in the secondary (grey, smaller) style, e.g. dates. */
    public static void secondary(Grid.Column<?> column) {
        column.setPartNameGenerator(item -> "secondary-cell");
    }

    /** Shows a column's text in monospace, e.g. URLs and paths. */
    public static void monospace(Grid.Column<?> column) {
        column.setPartNameGenerator(item -> "mono-cell");
    }

    /**
     * Gives a form dialog the common look: replaces its plain title with the icon tile, title and {@code subtitle},
     * and sets its width. The icon is a Vaadin icon name such as {@code vaadin:list} (e.g. the page's menu icon).
     */
    public static void styleDialog(Dialog dialog, String icon, String subtitle) {
        String title = Objects.requireNonNullElse(dialog.getHeaderTitle(), "");
        dialog.setHeaderTitle(null);
        dialog.addClassName("crud-dialog");
        dialog.setWidth("36rem");
        dialog.setMaxWidth("100%");
        dialog.getHeader().add(dialogHeader(new Icon(icon), title, subtitle));
        addRequiredNote(dialog);
    }

    /** Puts a "* Required" note at the start of the dialog footer, left of the buttons added after it. */
    public static void addRequiredNote(Dialog dialog) {
        var note = new Span("* Required");
        note.addClassName("crud-required-note");
        dialog.getFooter().add(note);
    }

    /**
     * Adds {@code options} (checkboxes, each with its helper text) to {@code form} on a titled panel spanning all
     * columns, e.g. "Account status" with Enabled and Not locked.
     */
    public static void addOptions(FormLayout form, String title, Checkbox... options) {
        var heading = new Span(title);
        heading.addClassName("crud-form-options-title");
        var panel = new Div(heading);
        panel.add(options);
        panel.addClassName("crud-form-options");
        form.add(panel);
        form.setColspan(panel, 2);
    }

    /** Icon-only Refresh button with a tooltip. */
    public static Button refreshButton(ComponentEventListener<ClickEvent<Button>> listener) {
        var button = new Button(VaadinIcon.REFRESH.create(), listener);
        button.setTooltipText("Reload");
        button.setAriaLabel("Refresh");
        return button;
    }

    /** Form dialog header: an icon tile, the title and a short explanation. */
    public static Component dialogHeader(Icon icon, String title, String subtitle) {
        var iconTile = new Div(icon);
        iconTile.addClassName("crud-dialog-icon");

        var titleText = new H2(title);
        titleText.addClassName("crud-dialog-title");
        var subtitleText = new Span(subtitle);
        subtitleText.addClassName("crud-dialog-subtitle");

        var text = new VerticalLayout(titleText, subtitleText);
        text.setPadding(false);
        text.setSpacing(false);

        var header = new HorizontalLayout(iconTile, text);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    /** Number of items in the grid ignoring the search filter (0 when it has no in-memory items). */
    private static int totalCount(Grid<?> grid) {
        return grid.getDataProvider() instanceof ListDataProvider<?> provider ? provider.getItems().size() : 0;
    }

    /** A yes/no flag as a pill: "Yes" in green, "No" in grey. */
    public static Span yesNo(boolean value) {
        return statusPill(value ? "Yes" : "No", value ? "good" : "neutral");
    }

    /** A locked flag as a pill: "Locked" in red, "No" in grey. */
    public static Span locked(boolean locked) {
        return statusPill(locked ? "Locked" : "No", locked ? "bad" : "neutral");
    }

    /** A short status as a pill; {@code tone} is {@code good}, {@code bad} or {@code neutral}. */
    public static Span statusPill(String text, String tone) {
        var pill = new Span(text);
        pill.addClassNames("status-pill", "status-" + tone);
        return pill;
    }

    /** Text in the given style: {@code primary}, {@code secondary} or {@code muted}. */
    public static Span text(String value, String style) {
        var span = new Span(value);
        span.addClassName("crud-" + style + "-text");
        return span;
    }
    /**
     * Adds the live preview box at the top of a form (spanning all its columns) and returns it, to be filled with
     * {@link #fillPreview}.
     */
    public static Div addPreview(FormLayout form) {
        var preview = new Div();
        preview.addClassName("crud-form-preview");
        form.addComponentAsFirst(preview);
        form.setColspan(preview, 2);
        return preview;
    }

    /** Runs {@code update} whenever one of {@code fields} changes; text fields report every keystroke. */
    public static void onChange(Runnable update, HasValue<?, ?>... fields) {
        for (var field : fields) {
            if (field instanceof HasValueChangeMode mode) {
                mode.setValueChangeMode(ValueChangeMode.EAGER);
            }
            field.addValueChangeListener(event -> update.run());
        }
    }

    /** Preview text in {@code style} ({@code primary} or {@code secondary}), or {@code placeholder} muted when blank. */
    public static Span previewText(@Nullable String value, String placeholder, String style) {
        boolean blank = value == null || value.isBlank();
        return text(blank ? placeholder : value.strip(), blank ? "muted" : style);
    }

    /** A URL or path in monospace for a preview, or {@code placeholder} muted when blank. */
    public static Span previewUrl(@Nullable String value, String placeholder) {
        boolean blank = value == null || value.isBlank();
        return text(blank ? placeholder : value.strip(), blank ? "muted" : "url");
    }

    /** A drop-down item of a lookup value: its name as a code pill and its description in grey. */
    public static Component lookupItem(@Nullable String name, @Nullable String description) {
        var item = new HorizontalLayout(codePill(name, "—"));
        item.setAlignItems(FlexComponent.Alignment.CENTER);
        if (description != null && !description.isBlank()) {
            item.add(text(description, "secondary"));
        }
        return item;
    }

    /**
     * Turns {@code link} (to a list page of the row, e.g. a user's roles) into a count chip: the number of items and a
     * chevron, with {@code tooltip} (usually the item names) on hover; a dashed "Add" chip when there are none.
     */
    public static RouterLink countLink(RouterLink link, int count, String tooltip) {
        link.getElement().removeAllChildren();
        link.addClassName("count-link");
        if (count == 0) {
            link.addClassName("count-link-empty");
            link.add(VaadinIcon.PLUS.create(), new Span("Add"));
            link.getElement().setAttribute("title", "None yet. Open to add");
        } else {
            link.add(new Span(String.valueOf(count)), VaadinIcon.ANGLE_RIGHT.create());
            link.getElement().setAttribute("title", tooltip.isBlank() ? count + " item(s). Open to manage" : tooltip);
        }
        return link;
    }
    /**
     * Asks before a form dialog loses unsaved changes: closing it with Escape, a click outside or {@code cancel}
     * closes it right away when {@code hasChanges} is false, and otherwise asks "Discard changes?" first.
     * {@code cancel} must not close the dialog itself.
     */
    public static void guardUnsavedChanges(Dialog dialog, BooleanSupplier hasChanges, Button cancel) {
        Runnable close = () -> {
            if (!hasChanges.getAsBoolean()) {
                dialog.close();
                return;
            }
            confirmDialog("Discard changes?", "What you entered in this form has not been saved and will be lost.",
                    "Discard", event -> dialog.close()).open();
        };
        dialog.addDialogCloseActionListener(event -> close.run());
        cancel.addClickListener(event -> close.run());
    }

    /** Ctrl+Enter clicks {@code save} while its dialog is open; shown in the button's tooltip. */
    public static void saveShortcut(Button save) {
        save.addClickShortcut(Key.ENTER, KeyModifier.CONTROL);
        save.setTooltipText("Save (Ctrl+Enter)");
    }
    /**
     * Remembers the values of all fields inside {@code root} (e.g. a form dialog) now, and returns a check whether
     * any of them has changed since: for {@link #guardUnsavedChanges}. Call it once the form is filled.
     */
    public static BooleanSupplier changeTracker(Component root) {
        var fields = new ArrayList<HasValue<?, ?>>();
        collectFields(root, fields);
        var initial = fields.stream().map(field -> (Object) field.getValue()).toList();
        return () -> {
            for (int i = 0; i < fields.size(); i++) {
                if (!Objects.equals(fields.get(i).getValue(), initial.get(i))) {
                    return true;
                }
            }
            return false;
        };
    }

    private static void collectFields(Component component, List<HasValue<?, ?>> fields) {
        if (component instanceof HasValue<?, ?> field) {
            fields.add(field);
            return;
        }
        component.getChildren().forEach(child -> collectFields(child, fields));
    }

    /**
     * Gives a form dialog its common closing behaviour: Ctrl+Enter clicks {@code save}, and closing it (Cancel,
     * Escape, click outside) asks before discarding what was entered. Call it once the form is filled.
     */
    public static void formDialogKeys(Dialog dialog, Button save, Button cancel) {
        guardUnsavedChanges(dialog, changeTracker(dialog), cancel);
        saveShortcut(save);
    }

    /** A menu item's content: an icon and a text (e.g. in a page's More menu). */
    public static Component menuLabel(VaadinIcon icon, String text) {
        var label = new HorizontalLayout(icon.create(), new Span(text));
        label.setAlignItems(FlexComponent.Alignment.CENTER);
        label.setSpacing(false);
        label.addClassName("crud-menu-label");
        return label;
    }

    /**
     * {@code content} (e.g. a code pill) with a small copy button that puts {@code value} on the clipboard; the button
     * shows when the row is hovered (styles.css). Returns {@code content} alone when {@code value} is blank.
     */
    public static Component copyable(Component content, @Nullable String value) {
        if (value == null || value.isBlank()) {
            return content;
        }
        var copy = new Button(VaadinIcon.COPY_O.create());
        copy.addThemeVariants(ButtonVariant.TERTIARY);
        copy.addClassName("crud-copy");
        copy.setTooltipText("Copy");
        copy.setAriaLabel("Copy " + value);
        copy.addClickListener(event -> copy.getElement()
                .executeJs("return navigator.clipboard.writeText($0)", value)
                .then(ok -> Notification.show("Copied " + value, 2000, Notification.Position.BOTTOM_END),
                        error -> Notification.show("Could not copy (the browser blocked the clipboard)", 3000,
                                Notification.Position.BOTTOM_END)));

        var box = new HorizontalLayout(content, copy);
        box.addClassName("crud-copyable");
        box.setAlignItems(FlexComponent.Alignment.CENTER);
        box.setSpacing(false);
        return box;
    }
}
