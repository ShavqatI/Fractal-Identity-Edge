package com.icb.identity_edge.authserver.domain.open_authorization.client.setting;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;

import java.util.List;

public interface ClientSettingService {

    ClientSettingResponse toEntity(ClientSettingRequest dto);

    ClientSettingResponse create(Long clientId, ClientSettingRequest dto);
    ClientSettingResponse findByClientId(Long clientId);
    List<ClientSettingResponse> findAllByClientId(Long clientId);

    ClientSettingResponse findById(Long clientId, Long id);

    ClientSettingResponse update(Long clientId, Long id, ClientSettingRequest dto);

    void delete(Long clientId, Long id);

}
