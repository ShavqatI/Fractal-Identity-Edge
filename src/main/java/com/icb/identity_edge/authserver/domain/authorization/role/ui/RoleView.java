package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Optional;

/**
 * Roles page: a header (title, description, role count), a toolbar card (Add, Edit, Delete, search, Refresh) and the
 * {@link RoleGrid} on a card. Add opens an empty {@link RoleForm}; Edit and Delete work on the selected role;
 * double-clicking a row edits it. Every change is sent to the authorization
 * server through {@link RoleService}. Styles are in styles.css ({@code .crud-*}).
 */
@PermitAll
@Route("authorization-server/roles")
@PageTitle("Roles · Identity Edge")
@Menu(order = 2, icon = "vaadin:shield", title = "Roles")
class RoleView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(RoleView.class);

    private final RoleService roleService;
    private final Validator validator;
    private final RoleGrid grid = new RoleGrid();
    private final Span count = new Span();

    private final Button addButton = new Button("Add role", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(),
            event -> selectedRole().ifPresent(this::edit));
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(),
            event -> selectedRole().ifPresent(this::delete));
    private final Button refreshButton = new Button(VaadinIcon.REFRESH.create(), event -> refresh());

    RoleView(RoleService roleService, Validator validator) {
        this.roleService = roleService;
        this.validator = validator;

        addClassName("crud-view");
        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);
        refreshButton.setTooltipText("Reload from the authorization server");
        refreshButton.setAriaLabel("Refresh");

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> edit(event.getItem()));

        CrudUi.styleGrid(grid);
        var actionBar = createActionBar();
        CrudUi.styleToolbar(actionBar, grid);
        var gridCard = CrudUi.gridCard(actionBar, grid);

        setSizeFull();
        add(CrudUi.pageHeader(getClass(), "Roles", count, "Roles group permissions on the authorization server. "
                + "Assign them to users to grant access to resources."), gridCard);
        setFlexGrow(1, gridCard);
        refresh();
    }

    /** The CRUD toolbar above the grid. Edit and Delete are enabled only while a role is selected. */
    private Component createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by code or name");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> {
            grid.search(event.getValue());
            updateCount();
        });
        search.setWidth("20em");

        var spacer = new Div();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, search, refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    private void updateActionBar() {
        boolean selected = selectedRole().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    /** "12 roles", or "3 of 12" while a search hides some. */
    private void updateCount() {
        int total = grid.totalCount();
        int shown = grid.shownCount();
        count.setText(CrudUi.countText(shown, total, "role", "roles"));
    }

    private Optional<RoleResponse> selectedRole() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load roles", () -> {
            grid.setItems(roleService.findAll());
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
        updateCount();
    }

    /** Loads the role by id from the server, so the form shows its current values, and opens the form. */
    private void edit(RoleResponse role) {
        call("load role", () -> openForm(roleService.findById(role.id())), () -> { });
    }

    private void delete(RoleResponse role) {
        var confirm = CrudUi.confirmDialog("Delete role " + role.code() + "?",
                "The role \"" + role.name() + "\" will be deleted on the authorization server. "
                        + "Users that have it lose its permissions.",
                "Delete", event -> call("delete role", () -> {
                    roleService.delete(role.id());
                    refresh();
                    showSuccess("Role " + role.code() + " deleted");
                }, () -> { }));
        confirm.open();
    }

    /** Opens the form for a new role ({@code role} is {@code null}) or for editing {@code role}. */
    private void openForm(@Nullable RoleResponse role) {
        var form = new RoleForm(validator);
        form.setRole(role);

        var dialog = new Dialog();
        dialog.addClassName("crud-dialog");
        dialog.setWidth("34rem");
        dialog.setMaxWidth("100%");
        dialog.getHeader().add(CrudUi.dialogHeader(VaadinIcon.SHIELD, role == null ? "New role" : "Edit role",
                role == null ? "Create a role on the authorization server."
                        : "Change the code or name of " + role.code() + "."));
        dialog.add(form);

        var save = new Button(role == null ? "Create role" : "Save changes", VaadinIcon.CHECK.create(),
                event -> form.toRequest().ifPresent(request -> call("save role", () -> {
                    if (role == null) {
                        roleService.create(request);
                    } else {
                        roleService.update(role.id(), request);
                    }
                    dialog.close();
                    refresh();
                    showSuccess("Role " + request.code() + " saved");
                }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.addRequiredNote(dialog);
        CrudUi.formDialogKeys(dialog, save, cancel);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /** Runs a call to the authorization server; on failure shows an error notification and runs {@code onError}. */
    private void call(String action, Runnable call, Runnable onError) {
        try {
            call.run();
        } catch (RestClientException e) {
            log.warn("Failed to {}", action, e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (authorization server not reachable)";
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
