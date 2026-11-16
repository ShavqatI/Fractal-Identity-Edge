package com.icb.identity_edge.gateway.domain.open_authorization.client.setting.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.ClientSettingService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.Objects;

/**
 * Settings of one client (PKCE, consent, JWK set URL), at {@code gateway/clients/settings/{clientId}}.
 * Opened from the Clients page.
 */
@PermitAll
@Route("gateway/clients/settings")
public class ClientSettingView extends ClientChildView<ClientSettingResponse, ClientSettingRequest> {

    private final ClientSettingService service;

    ClientSettingView(ClientService clientService, ClientSettingService service) {
        super(clientService, new ClientSettingGrid());
        this.service = service;
    }

    @Override
    protected String itemsLabel() {
        return "Settings";
    }

    @Override
    protected String itemLabel() {
        return "setting";
    }

    @Override
    protected List<ClientSettingResponse> findAll(Long clientId) {
        return Objects.requireNonNullElse(service.findAllByClientId(clientId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long clientId, ClientSettingRequest request) {
        service.create(clientId, request).block();
    }

    @Override
    protected void update(Long clientId, Long id, ClientSettingRequest request) {
        service.update(clientId, id, request).block();
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id).block();
    }

    @Override
    protected Long idOf(ClientSettingResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientSettingResponse item) {
        return text(item.jwkSetUrl());
    }

    @Override
    protected ClientChildForm<ClientSettingResponse, ClientSettingRequest> createForm() {
        return new ClientSettingForm();
    }
}
