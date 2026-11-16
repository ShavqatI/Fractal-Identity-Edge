package com.icb.identity_edge.authserver.domain.authorization.permission.ui;

import com.icb.identity_edge.authserver.domain.authorization.permission.PermissionService;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.resource.ResourceService;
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
import java.util.Optional;

/**
 * Permissions page: a header (title, description, permission count), a toolbar card (Add, Edit, Delete, search,
 * Refresh) and the {@link PermissionGrid} on a card. Add opens an empty {@link PermissionForm}; Edit and Delete work
 * on the selected permission; double-clicking a row edits it. The form's role and resource lists are loaded from the
 * authorization server when it opens. Every change is sent through {@link PermissionService}.
 */
@PermitAll
@Route("authorization-server/permissions")
@PageTitle("Permissions · Identity Edge")
@Menu(order = 4, icon = "vaadin:lock", title = "Permissions")
class PermissionView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(PermissionView.class);

    private final PermissionService permissionService;
    private final RoleService roleService;
    private final ResourceService resourceService;
    private final PermissionGrid grid = new PermissionGrid();
    private final Span count = new Span();

    private final Button addButton = new Button("Add permission", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(),
            event -> selectedPermission().ifPresent(this::edit));
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(),
            event -> selectedPermission().ifPresent(this::delete));
    private final Button refreshButton = new Button(VaadinIcon.REFRESH.create(), event -> refresh());

    PermissionView(PermissionService permissionService, RoleService roleService, ResourceService resourceService) {
        this.permissionService = permissionService;
        this.roleService = roleService;
        this.resourceService = resourceService;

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
        add(CrudUi.pageHeader(getClass(), "Permissions", count, "Permissions decide which role may call which resource "
                + "(HTTP method and URL) through the authorization server."), gridCard);
        setFlexGrow(1, gridCard);
        refresh();
    }

    /** The CRUD toolbar above the grid. Edit and Delete are enabled only while a permission is selected. */
    private Component createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by role, resource, URL or method");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> {
            grid.search(event.getValue());
            updateCount();
        });
        search.setWidth("22em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
        search.setAutocomplete(Autocomplete.OFF);

        var spacer = new Div();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, search, refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    private void updateActionBar() {
        boolean selected = selectedPermission().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private void updateCount() {
        count.setText(CrudUi.countText(grid.shownCount(), grid.totalCount(), "permission", "permissions"));
    }

    private Optional<PermissionResponse> selectedPermission() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load permissions", () -> {
            grid.setItems(permissionService.findAll());
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
        updateCount();
    }

    /** Loads the permission by id from the server, so the form shows its current values, and opens the form. */
    private void edit(PermissionResponse permission) {
        call("load permission", () -> openForm(permissionService.findById(permission.id())), () -> { });
    }

    private void delete(PermissionResponse permission) {
        var confirm = CrudUi.confirmDialog("Delete permission?",
                "The permission of " + PermissionGrid.role(permission) + " will be deleted on the authorization "
                        + "server. The role can no longer call this resource.",
                "Delete", event -> call("delete permission", () -> {
                    permissionService.delete(permission.id());
                    refresh();
                    showSuccess("Permission deleted");
                }, () -> { }));
        confirm.open();
    }

    /** Opens the form for a new permission ({@code permission} is {@code null}) or for editing {@code permission}. */
    private void openForm(@Nullable PermissionResponse permission) {
        call("load roles and resources", () -> {
            var form = new PermissionForm(roleService.findAll(), resourceService.findAll());
            form.setPermission(permission);

            var dialog = new Dialog();
            dialog.addClassName("crud-dialog");
            dialog.setWidth("38rem");
            dialog.setMaxWidth("100%");
            dialog.getHeader().add(CrudUi.dialogHeader(VaadinIcon.LOCK,
                    permission == null ? "New permission" : "Edit permission",
                    permission == null ? "Allow a role to call a resource."
                            : "Change the role or the resource of this permission."));
            dialog.add(form);

            var save = new Button(permission == null ? "Create permission" : "Save changes",
                    VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request ->
                    call("save permission", () -> {
                        if (permission == null) {
                            permissionService.create(request);
                        } else {
                            permissionService.update(permission.id(), request);
                        }
                        dialog.close();
                        refresh();
                        showSuccess("Permission saved");
                    }, () -> { })));
            save.addThemeVariants(ButtonVariant.PRIMARY);
            var cancel = new Button("Cancel");
            CrudUi.addRequiredNote(dialog);
            CrudUi.formDialogKeys(dialog, save, cancel);
            dialog.getFooter().add(cancel, save);
            dialog.open();
        }, () -> { });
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
