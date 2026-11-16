package com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.AuthorizationGrantTypeService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.ClientAuthorizationGrantTypeService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Objects;

/**
 * Grant types of one client, at {@code gateway/clients/grant-types/{clientId}}. Opened from the Clients page.
 */
@PermitAll
@Route("gateway/clients/grant-types")
public class ClientAuthorizationGrantTypeView extends ClientChildView<ClientAuthorizationGrantTypeResponse, ClientAuthorizationGrantTypeRequest> {

    private final ClientAuthorizationGrantTypeService service;
    private final AuthorizationGrantTypeService authorizationGrantTypeService;

    ClientAuthorizationGrantTypeView(ClientService clientService, ClientAuthorizationGrantTypeService service, AuthorizationGrantTypeService authorizationGrantTypeService) {
        super(clientService, new ClientAuthorizationGrantTypeGrid());
        this.service = service;
        this.authorizationGrantTypeService = authorizationGrantTypeService;
    }

    @Override
    protected String itemsLabel() {
        return "Grant types";
    }

    @Override
    protected String itemLabel() {
        return "grant type";
    }

    @Override
    protected List<ClientAuthorizationGrantTypeResponse> findAll(Long clientId) {
        return Objects.requireNonNullElse(service.findAllByClientId(clientId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long clientId, ClientAuthorizationGrantTypeRequest request) {
        service.create(clientId, request).block();
    }

    @Override
    protected void update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest request) {
        service.update(clientId, id, request).block();
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id).block();
    }

    @Override
    protected Long idOf(ClientAuthorizationGrantTypeResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientAuthorizationGrantTypeResponse item) {
        return item.authorizationGrantType() == null ? "" : text(item.authorizationGrantType().name(), item.authorizationGrantType().description());
    }

    @Override
    protected ClientChildForm<ClientAuthorizationGrantTypeResponse, ClientAuthorizationGrantTypeRequest> createForm() {
        return new ClientAuthorizationGrantTypeForm(
                Objects.requireNonNullElse(authorizationGrantTypeService.findAll().collectList().block(), List.of()));
    }
}
