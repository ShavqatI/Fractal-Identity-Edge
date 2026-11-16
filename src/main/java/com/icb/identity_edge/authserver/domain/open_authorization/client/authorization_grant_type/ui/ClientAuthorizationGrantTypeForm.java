package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding a grant type to a client. Produces a {@link ClientAuthorizationGrantTypeRequest}.
 */
class ClientAuthorizationGrantTypeForm extends FormLayout implements ClientChildForm<ClientAuthorizationGrantTypeResponse, ClientAuthorizationGrantTypeRequest> {

    private final Div preview;
    private final ComboBox<AuthorizationGrantTypeResponse> authorizationGrantType = new ComboBox<>("Grant type");

    ClientAuthorizationGrantTypeForm(List<AuthorizationGrantTypeResponse> items) {
        authorizationGrantType.setItems(items);
        authorizationGrantType.setItemLabelGenerator(AuthorizationGrantTypeResponse::name);
        authorizationGrantType.setRequiredIndicatorVisible(true);
        authorizationGrantType.setErrorMessage("Grant type is required");
        authorizationGrantType.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        authorizationGrantType.setPlaceholder("Choose a grant type");
        authorizationGrantType.setPrefixComponent(VaadinIcon.TICKET.create());
        add(authorizationGrantType);
        setColspan(authorizationGrantType, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, authorizationGrantType);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientAuthorizationGrantTypeResponse item) {
        Long id = item == null || item.authorizationGrantType() == null ? null : item.authorizationGrantType().id();
        authorizationGrantType.getListDataView().getItems()
                .filter(candidate -> Objects.equals(candidate.id(), id))
                .findFirst()
                .ifPresentOrElse(authorizationGrantType::setValue, authorizationGrantType::clear);
    }

    @Override
    public Optional<ClientAuthorizationGrantTypeRequest> toRequest() {
        authorizationGrantType.setInvalid(authorizationGrantType.isEmpty());
        return authorizationGrantType.isEmpty() ? Optional.empty() : Optional.of(new ClientAuthorizationGrantTypeRequest(authorizationGrantType.getValue().id()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var value = authorizationGrantType.getValue();
        CrudUi.fillPreview(preview, CrudUi.codePill(value == null ? null : value.name(), "not chosen"),
                CrudUi.previewText(value == null ? null : value.description(), "Choose a grant type below", "secondary"));
    }
}
