package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.base.ui.ViewTitle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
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
 * Roles page: an action bar (Add, Edit, Delete, Refresh) above a {@link RoleGrid}. Add opens an empty
 * {@link RoleForm}; Edit and Delete work on the role selected in the grid, by its id. Every change is sent to the
 * authorization server through {@link RoleService}.
 */
@PermitAll
@Route("authorization-server/roles")
@PageTitle("Roles")
@Menu(order = 2, icon = "vaadin:shield", title = "Roles")
class RoleView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(RoleView.class);

    private final RoleService roleService;
    private final Validator validator;
    private final RoleGrid grid = new RoleGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    private final Button refreshButton = new Button("Refresh", VaadinIcon.REFRESH.create(), event -> refresh());

    RoleView(RoleService roleService, Validator validator) {
        this.roleService = roleService;
        this.validator = validator;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());

        setSizeFull();
        add(new ViewTitle("Roles"), createActionBar(), grid);
        refresh();
    }

    /** The CRUD panel above the grid. Edit and Delete are enabled only while a role is selected. */
    private HorizontalLayout createActionBar() {
        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, refreshButton);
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

    private Optional<RoleResponse> selectedRole() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load roles", () -> grid.setItems(roleService.findAll()), () -> grid.setItems(List.of()));
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected role by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedRole().ifPresent(selected ->
                call("load role", () -> openForm(roleService.findById(selected.id())), () -> { }));
    }

    private void deleteSelected() {
        selectedRole().ifPresent(role -> {
            var confirm = new ConfirmDialog("Delete role " + role.code() + "?",
                    "The role \"" + role.name() + "\" will be deleted on the authorization server.",
                    "Delete", event -> call("delete role", () -> {
                        roleService.delete(role.id());
                        refresh();
                        showSuccess("Role " + role.code() + " deleted");
                    }, () -> { }));
            confirm.setConfirmButtonTheme("error primary");
            confirm.setCancelable(true);
            confirm.open();
        });
    }

    /** Opens the form for a new role ({@code role} is {@code null}) or for editing {@code role}. */
    private void openForm(@Nullable RoleResponse role) {
        var form = new RoleForm(validator);
        form.setRole(role);

        var dialog = new Dialog(role == null ? "New role" : "Edit role " + role.code());
        dialog.add(form);

        var save = new Button("Save", event -> form.toRequest().ifPresent(request -> call("save role", () -> {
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
        var cancel = new Button("Cancel", event -> dialog.close());
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /** Runs a call to the authorization server; on failure shows an error notification and runs {@code onError}. */
    private void call(String action, Runnable call, Runnable onError) {
        try {
            call.run();
        } catch (RestClientException e) {
            log.warn("Failed to {}", action, e);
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
