package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Form for creating or editing a client. Produces a {@link ClientRequest}; name, client ID and secret are required.
 * <p>
 * Authentication methods, grant types and scopes can be chosen when creating a client. When editing, those pickers
 * are hidden and the request has empty lists, because the authorization server adds the lists of an update to the
 * existing ones. Redirect URIs, settings and token settings, and the lists of existing clients, are managed on their
 * own pages, opened from the link columns of the Clients page.
 */
class  ClientForm extends FormLayout {

    /** What the pickers of a new client offer; each list is empty when it could not be loaded. */
    record Choices(List<AuthenticationMethodResponse> authenticationMethods,
                   List<AuthorizationGrantTypeResponse> grantTypes,
                   List<ScopeResponse> scopes) {
        static final Choices NONE = new Choices(List.of(), List.of(), List.of());
    }

    private final Div preview;
    private final TextField name = new TextField("Name");
    private final TextField clientId = new TextField("Client ID");
    private final PasswordField clientSecret = new PasswordField("Client secret");
    private final MultiSelectComboBox<AuthenticationMethodResponse> authenticationMethods;
    private final MultiSelectComboBox<AuthorizationGrantTypeResponse> grantTypes;
    private final MultiSelectComboBox<ScopeResponse> scopes;
    private final Checkbox enabled = new Checkbox("Enabled");
    private final Checkbox accountNonLocked = new Checkbox("Not locked");
    private final Checkbox accountNonExpired = new Checkbox("Not expired");
    private final Checkbox credentialsNonExpired = new Checkbox("Credentials not expired");

    /** Whether the form is for a new client; only then are the lists sent. */
    private boolean creating = true;

    ClientForm(Choices choices) {
        name.setRequiredIndicatorVisible(true);
        name.setMaxLength(100);
        clientId.setRequiredIndicatorVisible(true);
        clientId.setMaxLength(100);
        clientSecret.setRequiredIndicatorVisible(true);
        clientSecret.setMaxLength(100);
        // Not a login form: keeps the browser from autofilling saved credentials.
        clientSecret.setAutocomplete(Autocomplete.NEW_PASSWORD);
        clientId.setAutocomplete(Autocomplete.OFF);
        name.setPlaceholder("Internet banking web");
        name.setPrefixComponent(VaadinIcon.DESKTOP.create());
        clientId.setPlaceholder("ibanking-web");
        clientId.setPrefixComponent(VaadinIcon.TAG.create());
        clientId.setHelperText("Sent by the application when it asks for tokens");
        clientSecret.setPrefixComponent(VaadinIcon.KEY.create());

        authenticationMethods = picker("Authentication methods", choices.authenticationMethods(),
                AuthenticationMethodResponse::name, AuthenticationMethodResponse::description,
                "How the client proves its identity, e.g. client_secret_basic");
        grantTypes = picker("Grant types", choices.grantTypes(),
                AuthorizationGrantTypeResponse::name, AuthorizationGrantTypeResponse::description,
                "How the client gets tokens, e.g. client_credentials or authorization_code");
        scopes = picker("Scopes", choices.scopes(), ScopeResponse::name, ScopeResponse::description,
                "What the client's tokens may be used for");

        add(name, clientId, clientSecret, authenticationMethods, grantTypes, scopes);
        enabled.setHelperText("Disabled clients can't get tokens");
        accountNonLocked.setHelperText("Untick to lock the client out");
        accountNonExpired.setHelperText("Untick to mark the client as expired");
        credentialsNonExpired.setHelperText("Untick when the client secret has to be renewed");
        CrudUi.addOptions(this, "Account status", enabled, accountNonLocked, accountNonExpired, credentialsNonExpired);
        setColspan(clientSecret, 2);
        setColspan(scopes, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, name, clientId, grantTypes, enabled, accountNonLocked);
        updatePreview();
    }

    private static <T> MultiSelectComboBox<T> picker(String label, List<T> items, Function<T, String> itemName,
                                                     Function<T, @Nullable String> description, String helper) {
        var picker = new MultiSelectComboBox<T>(label);
        picker.setItems(items);
        picker.setItemLabelGenerator(itemName::apply);
        picker.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(itemName.apply(item),
                description.apply(item))));
        picker.setPlaceholder(items.isEmpty() ? "None available" : "Choose");
        picker.setHelperText("Optional. " + helper + ". More can be added later on the client's pages");
        picker.setEnabled(!items.isEmpty());
        picker.setSelectedItemsOnTop(true);
        return picker;
    }

    /** Fills the form from an existing client, or sets new-client defaults when {@code client} is {@code null}. */
    void setClient(@Nullable ClientResponse client) {
        name.setValue(client == null ? "" : client.name());
        clientId.setValue(client == null ? "" : client.clientId());
        clientSecret.clear();
        clientSecret.setHelperText(client == null ? "" : "Saving replaces the client's secret with this one");
        enabled.setValue(client == null || client.enabled());
        accountNonLocked.setValue(client == null || client.accountNonLocked());
        accountNonExpired.setValue(client == null || client.accountNonExpired());
        credentialsNonExpired.setValue(client == null || client.credentialsNonExpired());
        creating = client == null;
        for (MultiSelectComboBox<?> picker : List.of(authenticationMethods, grantTypes, scopes)) {
            picker.clear();
            picker.setVisible(creating);
        }
    }

    /** Returns the request, or empty and marks the empty required fields. */
    Optional<ClientRequest> toRequest() {
        boolean valid = required(name, "Name is required")
                & required(clientId, "Client ID is required")
                & required(clientSecret, "Client secret is required");
        if (!valid) {
            return Optional.empty();
        }
        return Optional.of(new ClientRequest(name.getValue().strip(), clientId.getValue().strip(),
                clientSecret.getValue(), accountNonExpired.getValue(), accountNonLocked.getValue(),
                credentialsNonExpired.getValue(), enabled.getValue(),
                selected(authenticationMethods, method -> new ClientAuthenticationMethodRequest(method.id())),
                selected(grantTypes, grantType -> new ClientAuthorizationGrantTypeRequest(grantType.id())),
                List.of(),
                selected(scopes, scope -> new ClientScopeRequest(scope.id())),
                List.of(), List.of()));
    }

    /** The items chosen in {@code picker} as requests, in the picker's order; none when editing. */
    private <T, R> List<R> selected(MultiSelectComboBox<T> picker, Function<T, R> toRequest) {
        if (!creating) {
            return List.of();
        }
        return picker.getListDataView().getItems()
                .filter(picker.getSelectedItems()::contains)
                .map(toRequest)
                .toList();
    }

    private static <F extends HasValue<?, String> & HasValidation> boolean required(F field, String message) {
        boolean blank = field.getValue().isBlank();
        field.setErrorMessage(message);
        field.setInvalid(blank);
        return !blank;
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.previewText(name.getValue(), "Client name", "primary"),
                CrudUi.codePill(clientId.getValue(), "client-id"),
                CrudUi.statusPill(enabled.getValue() ? "Enabled" : "Disabled", enabled.getValue() ? "good" : "neutral"),
                CrudUi.locked(!accountNonLocked.getValue()));
        if (creating) {
            grantTypes.getListDataView().getItems()
                    .filter(grantTypes.getSelectedItems()::contains)
                    .forEach(grantType -> preview.add(CrudUi.codePill(grantType.name(), "")));
        }
    }
}
