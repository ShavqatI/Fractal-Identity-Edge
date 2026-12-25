package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.ui;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.RedirectUriType;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding or editing a redirect URI of a client. The URI and the type are required.
 */
class ClientRedirectUriForm extends FormLayout
        implements ClientChildForm<ClientRedirectUriResponse, ClientRedirectUriRequest> {

    private final Div preview;
    private final TextField uri = new TextField("URI");
    private final Select<RedirectUriType> type = new Select<>();
    private final TextArea description = new TextArea("Description");

    ClientRedirectUriForm() {
        uri.setRequiredIndicatorVisible(true);
        uri.setMaxLength(255);
        uri.setHelperText("e.g. https://app.example.com/login/oauth2/code/client");
        uri.setPrefixComponent(VaadinIcon.LINK.create());
        type.setLabel("Type");
        type.setItems(RedirectUriType.values());
        type.setItemLabelGenerator(ClientRedirectUriForm::label);
        type.setRequiredIndicatorVisible(true);
        type.setPlaceholder("Select a type");
        type.setHelperText("Callback receives the login code; post login is the page opened after login");
        description.setMaxLength(255);
        description.setPlaceholder("Which application or environment uses it");
        add(uri, type, description);
        setColspan(uri, 2);
        setColspan(type, 2);
        setColspan(description, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, uri, type, description);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientRedirectUriResponse item) {
        uri.setValue(item == null ? "" : item.uri());
        type.setValue(item == null ? null : item.type());
        description.setValue(item == null ? "" : Objects.requireNonNullElse(item.description(), ""));
    }

    @Override
    public Optional<ClientRedirectUriRequest> toRequest() {
        boolean uriMissing = uri.getValue().isBlank();
        uri.setErrorMessage("URI is required");
        uri.setInvalid(uriMissing);
        boolean typeMissing = type.getValue() == null;
        type.setErrorMessage("Type is required");
        type.setInvalid(typeMissing);
        if (uriMissing || typeMissing) {
            return Optional.empty();
        }
        return Optional.of(new ClientRedirectUriRequest(uri.getValue().strip(), description.getValue().strip(),
                type.getValue()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.previewUrl(uri.getValue(), "https://…"),
                CrudUi.previewText(label(type.getValue()), "No type", "secondary"),
                CrudUi.previewText(description.getValue(), "No description", "secondary"));
    }

    /** The type as shown to the user; empty if the gateway has none for the redirect URI. */
    static String label(@Nullable RedirectUriType type) {
        return switch (type) {
            case null -> "";
            case CALLBACK -> "Callback";
            case POST_LOGIN -> "Post login";
            case POST_LOGOUT -> "Post logout";
        };
    }
}
