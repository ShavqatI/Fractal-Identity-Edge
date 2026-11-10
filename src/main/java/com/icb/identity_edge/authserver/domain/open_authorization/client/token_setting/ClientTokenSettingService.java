package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting;

import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;

import java.util.List;

public interface ClientTokenSettingService {

    ClientTokenSettingResponse toEntity(ClientTokenSettingRequest dto);

    ClientTokenSettingResponse create(Long clientId, ClientTokenSettingRequest dto);
    List<ClientTokenSettingResponse> findAllByClientId(Long clientId);
    ClientTokenSettingResponse findByClientId(Long clientId);

    ClientTokenSettingResponse findById(Long clientId, Long id);

    ClientTokenSettingResponse update(Long clientId, Long id, ClientTokenSettingRequest dto);

    void delete(Long clientId, Long id);

}
