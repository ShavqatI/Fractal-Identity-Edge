package com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.AuthenticationMethodService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.ClientAuthenticationMethodService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Objects;

/**
 * Authentication methods of one client, at {@code gateway/clients/authentication-methods/{clientId}}. Opened from the Clients page.
 */
@PermitAll
@Route("gateway/clients/authentication-methods")
public class ClientAuthenticationMethodView extends ClientChildView<ClientAuthenticationMethodResponse, ClientAuthenticationMethodRequest> {

    private final ClientAuthenticationMethodService service;
    private final AuthenticationMethodService authenticationMethodService;

    ClientAuthenticationMethodView(ClientService clientService, ClientAuthenticationMethodService service, AuthenticationMethodService authenticationMethodService) {
        super(clientService, new ClientAuthenticationMethodGrid());
        this.service = service;
        this.authenticationMethodService = authenticationMethodService;
    }

    @Override
    protected String itemsLabel() {
        return "Authentication methods";
    }

    @Override
    protected String itemLabel() {
        return "authentication method";
    }

    @Override
    protected List<ClientAuthenticationMethodResponse> findAll(Long clientId) {
        return Objects.requireNonNullElse(service.findAllByClientId(clientId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long clientId, ClientAuthenticationMethodRequest request) {
        service.create(clientId, request).block();
    }

    @Override
    protected void update(Long clientId, Long id, ClientAuthenticationMethodRequest request) {
        service.update(clientId, id, request).block();
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id).block();
    }

    @Override
    protected Long idOf(ClientAuthenticationMethodResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientAuthenticationMethodResponse item) {
        return item.authenticationMethod() == null ? "" : text(item.authenticationMethod().name(), item.authenticationMethod().description());
    }

    @Override
    protected ClientChildForm<ClientAuthenticationMethodResponse, ClientAuthenticationMethodRequest> createForm() {
        return new ClientAuthenticationMethodForm(
                Objects.requireNonNullElse(authenticationMethodService.findAll().collectList().block(), List.of()));
    }
}
