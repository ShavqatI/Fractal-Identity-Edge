package com.icb.identity_edge.authserver.domain.open_authorization.client.setting;


import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;

import java.util.List;

public interface ClientSettingService {

    ClientSetting toEntity(ClientSettingRequest dto);

    ClientSetting create(Long clientId, ClientSettingRequest dto);
    ClientSetting findByClientId(Long clientId);
    List<ClientSetting> findAllByClientId(Long clientId);

    ClientSetting findById(Long clientId, Long id);

    ClientSetting update(Long clientId, Long id, ClientSettingRequest dto);

    void delete(Long clientId, Long id);

    ClientSettingResponse toDTO(ClientSetting entity);
}
