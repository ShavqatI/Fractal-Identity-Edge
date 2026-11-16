package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.ui;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding or editing a redirect URI of a client. The URI is required.
 */
class ClientRedirectUriForm extends FormLayout
        implements ClientChildForm<ClientRedirectUriResponse, ClientRedirectUriRequest> {

    private final Div preview;
    private final TextField uri = new TextField("URI");
    private final TextArea description = new TextArea("Description");

    ClientRedirectUriForm() {
        uri.setRequiredIndicatorVisible(true);
        uri.setMaxLength(255);
        uri.setHelperText("e.g. https://app.example.com/login/oauth2/code/client");
        uri.setPrefixComponent(VaadinIcon.LINK.create());
        description.setMaxLength(255);
        description.setPlaceholder("Which application or environment uses it");
        add(uri, description);
        setColspan(uri, 2);
        setColspan(description, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, uri, description);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientRedirectUriResponse item) {
        uri.setValue(item == null ? "" : item.uri());
        description.setValue(item == null ? "" : Objects.requireNonNullElse(item.description(), ""));
    }

    @Override
    public Optional<ClientRedirectUriRequest> toRequest() {
        if (uri.getValue().isBlank()) {
            uri.setErrorMessage("URI is required");
            uri.setInvalid(true);
            return Optional.empty();
        }
        uri.setInvalid(false);
        return Optional.of(new ClientRedirectUriRequest(uri.getValue().strip(), description.getValue().strip()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.previewUrl(uri.getValue(), "https://…"),
                CrudUi.previewText(description.getValue(), "No description", "secondary"));
    }
}
