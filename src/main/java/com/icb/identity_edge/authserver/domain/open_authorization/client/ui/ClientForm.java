package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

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
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Form for creating or editing a client. Produces a {@link ClientRequest}; name, client ID and secret are required.
 * <p>
 * Like the user form, the client's lists (authentication methods, grant types, redirect URIs, scopes, settings, token
 * settings) are not edited here; the request always has empty lists and they are managed on their own pages, opened
 * from the link columns of the Clients page.
 */
class ClientForm extends FormLayout {

    private final Div preview;
    private final TextField name = new TextField("Name");
    private final TextField clientId = new TextField("Client ID");
    private final PasswordField clientSecret = new PasswordField("Client secret");
    private final Checkbox enabled = new Checkbox("Enabled");
    private final Checkbox accountNonLocked = new Checkbox("Not locked");
    private final Checkbox accountNonExpired = new Checkbox("Not expired");
    private final Checkbox credentialsNonExpired = new Checkbox("Credentials not expired");

    ClientForm() {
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
        add(name, clientId, clientSecret);
        enabled.setHelperText("Disabled clients can't get tokens");
        accountNonLocked.setHelperText("Untick to lock the client out");
        accountNonExpired.setHelperText("Untick to mark the client as expired");
        credentialsNonExpired.setHelperText("Untick when the client secret has to be renewed");
        CrudUi.addOptions(this, "Account status", enabled, accountNonLocked, accountNonExpired, credentialsNonExpired);
        setColspan(clientSecret, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, name, clientId, enabled, accountNonLocked);
        updatePreview();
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
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of()));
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
    }
}
