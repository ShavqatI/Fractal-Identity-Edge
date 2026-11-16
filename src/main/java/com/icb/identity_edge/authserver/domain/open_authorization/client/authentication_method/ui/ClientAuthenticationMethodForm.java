package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding an authentication method to a client. Produces a {@link ClientAuthenticationMethodRequest}.
 */
class ClientAuthenticationMethodForm extends FormLayout implements ClientChildForm<ClientAuthenticationMethodResponse, ClientAuthenticationMethodRequest> {

    private final Div preview;
    private final ComboBox<AuthenticationMethodResponse> authenticationMethod = new ComboBox<>("Authentication method");

    ClientAuthenticationMethodForm(List<AuthenticationMethodResponse> items) {
        authenticationMethod.setItems(items);
        authenticationMethod.setItemLabelGenerator(AuthenticationMethodResponse::name);
        authenticationMethod.setRequiredIndicatorVisible(true);
        authenticationMethod.setErrorMessage("Authentication method is required");
        authenticationMethod.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        authenticationMethod.setPlaceholder("Choose an authentication method");
        authenticationMethod.setPrefixComponent(VaadinIcon.PASSWORD.create());
        add(authenticationMethod);
        setColspan(authenticationMethod, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, authenticationMethod);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientAuthenticationMethodResponse item) {
        Long id = item == null || item.authenticationMethod() == null ? null : item.authenticationMethod().id();
        authenticationMethod.getListDataView().getItems()
                .filter(candidate -> Objects.equals(candidate.id(), id))
                .findFirst()
                .ifPresentOrElse(authenticationMethod::setValue, authenticationMethod::clear);
    }

    @Override
    public Optional<ClientAuthenticationMethodRequest> toRequest() {
        authenticationMethod.setInvalid(authenticationMethod.isEmpty());
        return authenticationMethod.isEmpty() ? Optional.empty() : Optional.of(new ClientAuthenticationMethodRequest(authenticationMethod.getValue().id()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var value = authenticationMethod.getValue();
        CrudUi.fillPreview(preview, CrudUi.codePill(value == null ? null : value.name(), "not chosen"),
                CrudUi.previewText(value == null ? null : value.description(), "Choose an authentication method below", "secondary"));
    }
}
