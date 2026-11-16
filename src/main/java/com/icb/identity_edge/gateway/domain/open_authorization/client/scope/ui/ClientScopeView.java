package com.icb.identity_edge.gateway.domain.open_authorization.client.scope.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.scope.ScopeService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.ClientScopeService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Objects;

/**
 * Scopes of one client, at {@code gateway/clients/scopes/{clientId}}. Opened from the Clients page.
 */
@PermitAll
@Route("gateway/clients/scopes")
public class ClientScopeView extends ClientChildView<ClientScopeResponse, ClientScopeRequest> {

    private final ClientScopeService service;
    private final ScopeService scopeService;

    ClientScopeView(ClientService clientService, ClientScopeService service, ScopeService scopeService) {
        super(clientService, new ClientScopeGrid());
        this.service = service;
        this.scopeService = scopeService;
    }

    @Override
    protected String itemsLabel() {
        return "Scopes";
    }

    @Override
    protected String itemLabel() {
        return "scope";
    }

    @Override
    protected List<ClientScopeResponse> findAll(Long clientId) {
        return Objects.requireNonNullElse(service.findAllByClientId(clientId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long clientId, ClientScopeRequest request) {
        service.create(clientId, request).block();
    }

    @Override
    protected void update(Long clientId, Long id, ClientScopeRequest request) {
        service.update(clientId, id, request).block();
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id).block();
    }

    @Override
    protected Long idOf(ClientScopeResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientScopeResponse item) {
        return item.scope() == null ? "" : text(item.scope().name(), item.scope().description());
    }

    @Override
    protected ClientChildForm<ClientScopeResponse, ClientScopeRequest> createForm() {
        return new ClientScopeForm(
                Objects.requireNonNullElse(scopeService.findAll().collectList().block(), List.of()));
    }
}
