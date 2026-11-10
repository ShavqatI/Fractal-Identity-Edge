package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting;


import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;

import java.util.List;

public interface ClientTokenSettingService {

    ClientTokenSetting toEntity(ClientTokenSettingRequest dto);

    ClientTokenSetting create(Long clientId, ClientTokenSettingRequest dto);
    List<ClientTokenSetting> findAllByClientId(Long clientId);
    ClientTokenSetting findByClientId(Long clientId);

    ClientTokenSetting findById(Long clientId, Long id);

    ClientTokenSetting update(Long clientId, Long id, ClientTokenSettingRequest dto);

    void delete(Long clientId, Long id);

    ClientTokenSettingResponse toDTO(ClientTokenSetting entity);


}
