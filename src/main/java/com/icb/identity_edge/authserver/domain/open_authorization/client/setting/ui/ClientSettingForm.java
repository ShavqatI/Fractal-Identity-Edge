package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ui;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding or editing a setting of a client. Nothing is required; an empty JWK set URL is sent as empty.
 */
class ClientSettingForm extends FormLayout implements ClientChildForm<ClientSettingResponse, ClientSettingRequest> {

    private final Div preview;
    private final Checkbox proofKey = new Checkbox("Require proof key (PKCE)");
    private final Checkbox authorizationConsent = new Checkbox("Require authorization consent");
    private final TextField jwkSetUrl = new TextField("JWK set URL");

    ClientSettingForm() {
        jwkSetUrl.setMaxLength(255);
        add(jwkSetUrl);
        proofKey.setHelperText("Recommended for public clients such as single-page and mobile apps");
        authorizationConsent.setHelperText("Users must approve the requested scopes before a token is issued");
        CrudUi.addOptions(this, "Security", proofKey, authorizationConsent);
        setColspan(jwkSetUrl, 2);
        jwkSetUrl.setPrefixComponent(VaadinIcon.KEY.create());
        jwkSetUrl.setPlaceholder("https://app.example.com/.well-known/jwks.json");
        jwkSetUrl.setHelperText("Optional: where the client publishes its public keys");

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, proofKey, authorizationConsent, jwkSetUrl);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientSettingResponse item) {
        proofKey.setValue(item != null && item.proofKey());
        authorizationConsent.setValue(item != null && item.authorizationConsent());
        jwkSetUrl.setValue(item == null ? "" : Objects.requireNonNullElse(item.jwkSetUrl(), ""));
    }

    @Override
    public Optional<ClientSettingRequest> toRequest() {
        return Optional.of(new ClientSettingRequest(proofKey.getValue(), authorizationConsent.getValue(),
                jwkSetUrl.getValue().strip()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview,
                CrudUi.statusPill("PKCE " + (proofKey.getValue() ? "on" : "off"), proofKey.getValue() ? "good" : "neutral"),
                CrudUi.statusPill("Consent " + (authorizationConsent.getValue() ? "on" : "off"),
                        authorizationConsent.getValue() ? "good" : "neutral"),
                CrudUi.previewUrl(jwkSetUrl.getValue(), "No JWK set URL"));
    }
}
