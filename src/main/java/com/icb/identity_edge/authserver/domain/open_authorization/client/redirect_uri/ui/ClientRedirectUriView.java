package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.ClientRedirectUriService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

/**
 * Redirect URIs of one client, at {@code authorization-server/clients/redirect-uris/{clientId}}. Opened from the
 * Clients page.
 */
@PermitAll
@Route("authorization-server/clients/redirect-uris")
public class ClientRedirectUriView extends ClientChildView<ClientRedirectUriResponse, ClientRedirectUriRequest> {

    private final ClientRedirectUriService service;

    ClientRedirectUriView(ClientService clientService, ClientRedirectUriService service) {
        super(clientService, new ClientRedirectUriGrid());
        this.service = service;
    }

    @Override
    protected String itemsLabel() {
        return "Redirect URIs";
    }

    @Override
    protected String itemLabel() {
        return "redirect URI";
    }

    @Override
    protected List<ClientRedirectUriResponse> findAll(Long clientId) {
        return service.findAllByClientId(clientId);
    }

    @Override
    protected void create(Long clientId, ClientRedirectUriRequest request) {
        service.create(clientId, request);
    }

    @Override
    protected void update(Long clientId, Long id, ClientRedirectUriRequest request) {
        service.update(clientId, id, request);
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id);
    }

    @Override
    protected Long idOf(ClientRedirectUriResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientRedirectUriResponse item) {
        return text(item.uri(), item.description());
    }

    @Override
    protected ClientChildForm<ClientRedirectUriResponse, ClientRedirectUriRequest> createForm() {
        return new ClientRedirectUriForm();
    }
}
