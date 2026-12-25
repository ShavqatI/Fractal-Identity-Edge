package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.ClientRedirectUriService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Objects;

/**
 * Redirect URIs of one client, at {@code gateway/clients/redirect-uris/{clientId}}. Opened from the
 * Clients page.
 */
@PermitAll
@Route("gateway/clients/redirect-uris")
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
        return Objects.requireNonNullElse(service.findAllByClientId(clientId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long clientId, ClientRedirectUriRequest request) {
        service.create(clientId, request).block();
    }

    @Override
    protected void update(Long clientId, Long id, ClientRedirectUriRequest request) {
        service.update(clientId, id, request).block();
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id).block();
    }

    @Override
    protected Long idOf(ClientRedirectUriResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientRedirectUriResponse item) {
        return text(item.uri(), ClientRedirectUriForm.label(item.type()), item.description());
    }

    @Override
    protected ClientChildForm<ClientRedirectUriResponse, ClientRedirectUriRequest> createForm() {
        return new ClientRedirectUriForm();
    }
}
