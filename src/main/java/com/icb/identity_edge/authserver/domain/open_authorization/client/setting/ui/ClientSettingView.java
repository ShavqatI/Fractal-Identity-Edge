package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ClientSettingService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

/**
 * Settings of one client (PKCE, consent, JWK set URL), at {@code authorization-server/clients/settings/{clientId}}.
 * Opened from the Clients page.
 */
@PermitAll
@Route("authorization-server/clients/settings")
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
        return service.findAllByClientId(clientId);
    }

    @Override
    protected void create(Long clientId, ClientSettingRequest request) {
        service.create(clientId, request);
    }

    @Override
    protected void update(Long clientId, Long id, ClientSettingRequest request) {
        service.update(clientId, id, request);
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id);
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
