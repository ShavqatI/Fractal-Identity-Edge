package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.ClientTokenSettingService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildView;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.TokenFormatService;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

/**
 * Token settings of one client (token format and live time), at
 * {@code authorization-server/clients/token-settings/{clientId}}. Opened from the Clients page.
 */
@PermitAll
@Route("authorization-server/clients/token-settings")
public class ClientTokenSettingView extends ClientChildView<ClientTokenSettingResponse, ClientTokenSettingRequest> {

    private final ClientTokenSettingService service;
    private final TokenFormatService tokenFormatService;

    ClientTokenSettingView(ClientService clientService, ClientTokenSettingService service,
                           TokenFormatService tokenFormatService) {
        super(clientService, new ClientTokenSettingGrid());
        this.service = service;
        this.tokenFormatService = tokenFormatService;
    }

    @Override
    protected String itemsLabel() {
        return "Token settings";
    }

    @Override
    protected String itemLabel() {
        return "token setting";
    }

    @Override
    protected List<ClientTokenSettingResponse> findAll(Long clientId) {
        return service.findAllByClientId(clientId);
    }

    @Override
    protected void create(Long clientId, ClientTokenSettingRequest request) {
        service.create(clientId, request);
    }

    @Override
    protected void update(Long clientId, Long id, ClientTokenSettingRequest request) {
        service.update(clientId, id, request);
    }

    @Override
    protected void delete(Long clientId, Long id) {
        service.delete(clientId, id);
    }

    @Override
    protected Long idOf(ClientTokenSettingResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(ClientTokenSettingResponse item) {
        return text(item.tokenFormat() == null ? null : item.tokenFormat().name(), item.liveTime());
    }

    @Override
    protected ClientChildForm<ClientTokenSettingResponse, ClientTokenSettingRequest> createForm() {
        return new ClientTokenSettingForm(tokenFormatService.findAll());
    }
}
