package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.ScopeService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ClientScopeService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

/**
 * Scopes of one client, at {@code authorization-server/clients/scopes/{clientId}}. Opened from the Clients page.
 */
@PermitAll
@Route("authorization-server/clients/scopes")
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
        return service.findAllByClientId(clientId);
    }

    @Override
    protected void create(Long clientId, ClientScopeRequest request) {
        service.create(clientId, request);
    }

    @Override
    protected void update(Long clientId, Long id, ClientScopeRequest request) {
        service.update(clientId, id, request);
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id);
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
        return new ClientScopeForm(scopeService.findAll());
    }
}
