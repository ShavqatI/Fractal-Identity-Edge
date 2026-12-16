package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.UserService;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.ChangePasswordRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.ResetPasswordRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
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
 * Users page: an action bar above a {@link UserGrid}. Add opens an empty {@link UserForm}; Edit, Delete, Reset
 * password, Change password and Lock/Unlock work on the user selected in the grid, by its id. A user's roles open from the Roles
 * column link. Every change is sent to the authorization server through {@link UserService}.
 */
@PermitAll
@Route("authorization-server/users")
@PageTitle("Users · Identity Edge")
@Menu(order = 1, icon = "vaadin:users", title = "Users")
class   UserView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(UserView.class);

    private final UserService userService;
    private final RoleService roleService;
    private final Validator validator;
    private final UserGrid grid = new UserGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    /** "More" menu on the row-action segment: the less frequent actions on the selected user. */
    private final MenuBar moreMenu = new MenuBar();
    private final MenuItem moreItem = moreMenu.addItem(CrudUi.menuLabel(VaadinIcon.ELLIPSIS_DOTS_H, "More"));
    private final MenuItem resetPasswordItem = moreItem.getSubMenu()
            .addItem(CrudUi.menuLabel(VaadinIcon.KEY, "Reset password"), event -> resetPasswordOfSelected());
    private final MenuItem changePasswordItem = moreItem.getSubMenu()
            .addItem(CrudUi.menuLabel(VaadinIcon.PASSWORD, "Change password"), event -> changePasswordOfSelected());
    private final MenuItem lockItem = moreItem.getSubMenu()
            .addItem(CrudUi.menuLabel(VaadinIcon.LOCK, "Lock"), event -> toggleLockOfSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());

    UserView(UserService userService, RoleService roleService, Validator validator) {
        this.userService = userService;
        this.roleService = roleService;
        this.validator = validator;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> {
            grid.select(event.getItem());
            editSelected();
        });
        moreMenu.addThemeVariants(MenuBarVariant.TERTIARY);
        moreMenu.addClassName(CrudUi.ROW_ACTION);
        moreMenu.setTooltipText(moreItem, "Password and lock actions");

        setSizeFull();
        CrudUi.listPage(this, "Users", "People who can sign in through the authorization server, with their roles and passwords.", createActionBar(), grid,
                "user", "users");
        refresh();
    }

    /** The action panel above the grid. All actions except Add need a selected user. */
    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by username, role or provider");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("20em");
        // Stops the browser's password manager from filling the logged-in username in here (which would filter
        // the grid) when a password dialog opens.
        search.setAutocomplete(Autocomplete.OFF);

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, moreMenu, spacer, search,
                refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        actionBar.setWrap(true);
        return actionBar;
    }

    private void updateActionBar() {
        Optional<UserResponse> selected = selectedUser();
        List.of(editButton, deleteButton).forEach(button -> button.setEnabled(selected.isPresent()));
        List.of(moreItem, resetPasswordItem, changePasswordItem, lockItem)
                .forEach(item -> item.setEnabled(selected.isPresent()));
        boolean locked = selected.map(user -> !user.accountNonLocked()).orElse(false);
        lockItem.removeAll();
        lockItem.add(CrudUi.menuLabel(locked ? VaadinIcon.UNLOCK : VaadinIcon.LOCK, locked ? "Unlock" : "Lock"));
    }

    private Optional<UserResponse> selectedUser() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load users", () -> {
            grid.setItems(userService.findAll());
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected user by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedUser().ifPresent(selected ->
                call("load user", () -> openForm(userService.findById(selected.id())), () -> { }));
    }

    private void deleteSelected() {
        selectedUser().ifPresent(user -> confirm("Delete user " + user.username() + "?",
                "The user will be deleted on the authorization server.", "Delete",
                () -> call("delete user", () -> {
                    userService.delete(user.id());
                    refresh();
                    showSuccess("User " + user.username() + " deleted");
                }, () -> { })));
    }

    private void toggleLockOfSelected() {
        selectedUser().ifPresent(user -> {
            boolean locked = !user.accountNonLocked();
            String action = locked ? "Unlock" : "Lock";
            confirm(action + " user " + user.username() + "?",
                    locked ? "The user will be able to log in again." : "The user will not be able to log in.",
                    action, () -> call(action.toLowerCase() + " user", () -> {
                        if (locked) {
                            userService.unlockAccount(user.id());
                        } else {
                            userService.lockAccount(user.id());
                        }
                        refresh();
                        showSuccess("User " + user.username() + (locked ? " unlocked" : " locked"));
                    }, () -> { }));
        });
    }

    /** Sets a new password for the selected user without asking for the old one. */
    private void resetPasswordOfSelected() {
        selectedUser().ifPresent(user -> {
            var password = passwordField("New password");

            var dialog = new Dialog("Reset password of " + user.username());
            CrudUi.styleDialog(dialog, "vaadin:key", "Set a new password for this user.");
            // Wrapped like the change-password dialog: a full-width field placed directly in the dialog overflows
            // the content area and makes it scroll.
            dialog.add(new VerticalLayout(password));
            var save = new Button("Reset", event -> {
                if (!isValidPassword(password)) {
                    return;
                }
                call("reset password", () -> {
                    userService.resetPassword(user.id(), new ResetPasswordRequest(password.getValue()));
                    dialog.close();
                    showSuccess("Password of " + user.username() + " reset");
                }, () -> { });
            });
            save.addThemeVariants(ButtonVariant.PRIMARY);
            var cancel = new Button("Cancel");
            CrudUi.guardUnsavedChanges(dialog, () -> !password.isEmpty(), cancel);
            CrudUi.saveShortcut(save);
            dialog.getFooter().add(cancel, save);
            dialog.open();
        });
    }

    /** Changes the selected user's password; the server checks the old password. */
    private void changePasswordOfSelected() {
        selectedUser().ifPresent(user -> {
            var oldPassword = passwordField("Old password");
            var newPassword = passwordField("New password");

            var dialog = new Dialog("Change password of " + user.username());
            CrudUi.styleDialog(dialog, "vaadin:key", "The current password is required.");
            dialog.add(new VerticalLayout(oldPassword, newPassword));
            var save = new Button("Change", event -> {
                if (oldPassword.isEmpty()) {
                    oldPassword.setErrorMessage("Old password is required");
                    oldPassword.setInvalid(true);
                    return;
                }
                if (!isValidPassword(newPassword)) {
                    return;
                }
                call("change password", () -> {
                    userService.changePassword(user.id(),
                            new ChangePasswordRequest(oldPassword.getValue(), newPassword.getValue()));
                    dialog.close();
                    showSuccess("Password of " + user.username() + " changed");
                }, () -> { });
            });
            save.addThemeVariants(ButtonVariant.PRIMARY);
            var cancel = new Button("Cancel");
            CrudUi.guardUnsavedChanges(dialog, () -> !oldPassword.isEmpty() || !newPassword.isEmpty(), cancel);
            CrudUi.saveShortcut(save);
            dialog.getFooter().add(cancel, save);
            dialog.open();
        });
    }

    private static PasswordField passwordField(String label) {
        var field = new PasswordField(label);
        field.setRequiredIndicatorVisible(true);
        field.setMaxLength(50);
        field.setWidthFull();
        // Not a login form: keeps the browser from autofilling saved credentials.
        field.setAutocomplete(Autocomplete.NEW_PASSWORD);
        return field;
    }

    private static boolean isValidPassword(PasswordField field) {
        if (field.getValue().length() < 3) {
            field.setErrorMessage("Password must be between 3 and 50 characters");
            field.setInvalid(true);
            return false;
        }
        return true;
    }

    /** Opens the form for a new user ({@code user} is {@code null}) or for editing {@code user}. */
    private void openForm(@Nullable UserResponse user) {
        // Roles are only chosen for a new user (see UserForm), so only then are they loaded.
        var form = new UserForm(validator, user == null ? loadRoles() : List.of());
        form.setUser(user);

        var dialog = new Dialog(user == null ? "New user" : "Edit user " + user.username());
        CrudUi.styleDialog(dialog, "vaadin:users", user == null ? "Create a new user."
                : "Change the details of this user.");
        dialog.add(form);

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request -> call("save user", () -> {
            if (user == null) {
                userService.create(request);
            } else {
                userService.update(user.id(), request);
            }
            // The authorization server unlocks a user on every update; lock it again so editing keeps it locked.
            boolean relocked = user != null && !user.accountNonLocked();
            if (relocked) {
                userService.lockAccount(user.id());
            }
            dialog.close();
            refresh();
            showSuccess("User " + request.username() + " saved" + (relocked ? " (still locked)" : ""));
        }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.guardUnsavedChanges(dialog, form::hasChanges, cancel);
        CrudUi.saveShortcut(save);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /**
     * All roles, for the role picker of a new user. When they cannot be loaded the form still opens, without roles;
     * they can be added afterwards on the user's Roles page.
     */
    private List<RoleResponse> loadRoles() {
        try {
            return roleService.findAll();
        } catch (RestClientException e) {
            log.warn("Failed to load roles", e);
            Notification.show("Could not load roles. Create the user and add roles on its Roles page.", 5000,
                    Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.WARNING);
            return List.of();
        }
    }

    private static void confirm(String header, String text, String confirmText, Runnable onConfirm) {
        var confirm = CrudUi.confirmDialog(header, text, confirmText, event -> onConfirm.run());
        confirm.open();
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
