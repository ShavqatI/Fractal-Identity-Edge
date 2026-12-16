package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.AuthenticationMethodService;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.AuthorizationGrantTypeService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.ScopeService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ChangeSecretRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ResetSecretRequest;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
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
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Optional;

/**
 * Clients page, built like the Users page: an action bar above a {@link ClientGrid}. Add opens an empty
 * {@link ClientForm}; Edit, Delete, Reset secret, Change secret and Lock/Unlock work on the client selected in the grid, by its id.
 * The client's lists open from the link columns. Every change is sent through {@link ClientService}.
 */
@PermitAll
@Route("authorization-server/clients")
@PageTitle("Clients · Identity Edge")
@Menu(order = 9, icon = "vaadin:desktop", title = "Clients")
class ClientView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(ClientView.class);

    private final ClientService clientService;
    private final AuthenticationMethodService authenticationMethodService;
    private final AuthorizationGrantTypeService authorizationGrantTypeService;
    private final ScopeService scopeService;
    private final ClientGrid grid = new ClientGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    /** "More" menu on the row-action segment: the secret and lock actions on the selected client. */
    private final MenuBar moreMenu = new MenuBar();
    private final MenuItem moreItem = moreMenu.addItem(CrudUi.menuLabel(VaadinIcon.ELLIPSIS_DOTS_H, "More"));
    private final MenuItem resetSecretItem = moreItem.getSubMenu()
            .addItem(CrudUi.menuLabel(VaadinIcon.KEY, "Reset secret"), event -> resetSecretOfSelected());
    private final MenuItem changeSecretItem = moreItem.getSubMenu()
            .addItem(CrudUi.menuLabel(VaadinIcon.PASSWORD, "Change secret"), event -> changeSecretOfSelected());
    private final MenuItem lockItem = moreItem.getSubMenu()
            .addItem(CrudUi.menuLabel(VaadinIcon.LOCK, "Lock"), event -> toggleLockOfSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());

    ClientView(ClientService clientService, AuthenticationMethodService authenticationMethodService,
               AuthorizationGrantTypeService authorizationGrantTypeService, ScopeService scopeService) {
        this.clientService = clientService;
        this.authenticationMethodService = authenticationMethodService;
        this.authorizationGrantTypeService = authorizationGrantTypeService;
        this.scopeService = scopeService;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);
        moreMenu.addThemeVariants(MenuBarVariant.TERTIARY);
        moreMenu.addClassName(CrudUi.ROW_ACTION);
        moreMenu.setTooltipText(moreItem, "Secret and lock actions");

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> {
            grid.select(event.getItem());
            editSelected();
        });

        setSizeFull();
        CrudUi.listPage(this, "Clients", "Applications registered on the authorization server, with their secrets and settings.", createActionBar(), grid,
                "client", "clients");
        refresh();
    }

    /** The action panel above the grid. All actions except Add need a selected client. */
    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by name or client ID");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("20em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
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
        Optional<ClientResponse> client = selectedClient();
        boolean selected = client.isPresent();
        List.of(editButton, deleteButton).forEach(button -> button.setEnabled(selected));
        List.of(moreItem, resetSecretItem, changeSecretItem, lockItem).forEach(item -> item.setEnabled(selected));
        boolean locked = client.map(c -> !c.accountNonLocked()).orElse(false);
        lockItem.removeAll();
        lockItem.add(CrudUi.menuLabel(locked ? VaadinIcon.UNLOCK : VaadinIcon.LOCK, locked ? "Unlock" : "Lock"));
    }

    /** Locks the selected client, or unlocks it (which also clears its failed authentication attempts). */
    private void toggleLockOfSelected() {
        selectedClient().ifPresent(client -> {
            boolean locked = !client.accountNonLocked();
            String action = locked ? "Unlock" : "Lock";
            var confirm = CrudUi.confirmDialog(action + " client " + client.name() + "?",
                    locked ? "The client will be able to get tokens again, and its failed attempts are cleared."
                            : "The client will not be able to get tokens.",
                    action, event -> call(action.toLowerCase() + " client", () -> {
                        if (locked) {
                            clientService.unlock(client.id());
                        } else {
                            clientService.lock(client.id());
                        }
                        refresh();
                        showSuccess("Client " + client.name() + (locked ? " unlocked" : " locked"));
                    }, () -> { }));
            confirm.open();
        });
    }

    private Optional<ClientResponse> selectedClient() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load clients", () -> {
            grid.setItems(clientService.findAll());
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected client by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedClient().ifPresent(selected ->
                call("load client", () -> openForm(clientService.findById(selected.id())), () -> { }));
    }

    private void deleteSelected() {
        selectedClient().ifPresent(client -> {
            var confirm = CrudUi.confirmDialog("Delete client " + client.name() + "?",
                    "The client will be deleted on the authorization server.", "Delete",
                    event -> call("delete client", () -> {
                        clientService.delete(client.id());
                        refresh();
                        showSuccess("Client " + client.name() + " deleted");
                    }, () -> { }));
            confirm.open();
        });
    }

    /** Sets a new secret for the selected client without asking for the old one. */
    private void resetSecretOfSelected() {
        selectedClient().ifPresent(client -> {
            var secret = secretField("New secret");

            var dialog = new Dialog("Reset secret of " + client.name());
            CrudUi.styleDialog(dialog, "vaadin:key", "Set a new secret for this client.");
            dialog.add(new VerticalLayout(secret));
            var save = new Button("Reset", event -> {
                if (!isFilled(secret, "New secret is required")) {
                    return;
                }
                call("reset secret", () -> {
                    clientService.resetSecret(client.id(), new ResetSecretRequest(secret.getValue()));
                    dialog.close();
                    showSuccess("Secret of " + client.name() + " reset");
                }, () -> { });
            });
            save.addThemeVariants(ButtonVariant.PRIMARY);
            var cancel = new Button("Cancel");
            CrudUi.formDialogKeys(dialog, save, cancel);
            dialog.getFooter().add(cancel, save);
            dialog.open();
        });
    }

    /** Changes the selected client's secret; the server checks the old secret. */
    private void changeSecretOfSelected() {
        selectedClient().ifPresent(client -> {
            var oldSecret = secretField("Old secret");
            var newSecret = secretField("New secret");

            var dialog = new Dialog("Change secret of " + client.name());
            CrudUi.styleDialog(dialog, "vaadin:key", "The current secret is required.");
            dialog.add(new VerticalLayout(oldSecret, newSecret));
            var save = new Button("Change", event -> {
                boolean valid = isFilled(oldSecret, "Old secret is required")
                        & isFilled(newSecret, "New secret is required");
                if (!valid) {
                    return;
                }
                call("change secret", () -> {
                    clientService.changeSecret(client.id(),
                            new ChangeSecretRequest(oldSecret.getValue(), newSecret.getValue()));
                    dialog.close();
                    showSuccess("Secret of " + client.name() + " changed");
                }, () -> { });
            });
            save.addThemeVariants(ButtonVariant.PRIMARY);
            var cancel = new Button("Cancel");
            CrudUi.formDialogKeys(dialog, save, cancel);
            dialog.getFooter().add(cancel, save);
            dialog.open();
        });
    }

    private static PasswordField secretField(String label) {
        var field = new PasswordField(label);
        field.setRequiredIndicatorVisible(true);
        field.setMaxLength(100);
        field.setWidthFull();
        // Not a login form: keeps the browser from autofilling saved credentials.
        field.setAutocomplete(Autocomplete.NEW_PASSWORD);
        return field;
    }

    private static boolean isFilled(PasswordField field, String message) {
        boolean empty = field.getValue().isEmpty();
        field.setErrorMessage(message);
        field.setInvalid(empty);
        return !empty;
    }

    /**
     * The authentication methods, grant types and scopes a new client can be given. When they cannot be loaded the
     * form still opens, without them; they can be added afterwards on the client's pages.
     */
    private ClientForm.Choices loadChoices() {
        try {
            return new ClientForm.Choices(authenticationMethodService.findAll(),
                    authorizationGrantTypeService.findAll(), scopeService.findAll());
        } catch (RestClientException e) {
            log.warn("Failed to load client choices", e);
            Notification.show("Could not load authentication methods, grant types or scopes. Create the client and "
                            + "add them on its pages.", 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.WARNING);
            return ClientForm.Choices.NONE;
        }
    }

    /** Opens the form for a new client ({@code client} is {@code null}) or for editing {@code client}. */
    private void openForm(@Nullable ClientResponse client) {
        // The lists are only chosen for a new client (see ClientForm), so only then are they loaded.
        var form = new ClientForm(client == null ? loadChoices() : ClientForm.Choices.NONE);
        form.setClient(client);

        var dialog = new Dialog(client == null ? "New client" : "Edit client " + client.name());
        CrudUi.styleDialog(dialog, "vaadin:desktop", client == null ? "Create a new client."
                : "Change the details of this client.");
        dialog.add(form);

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request -> call("save client", () -> {
            if (client == null) {
                clientService.create(request);
            } else {
                clientService.update(client.id(), request);
            }
            dialog.close();
            refresh();
            showSuccess("Client " + request.name() + " saved");
        }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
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
