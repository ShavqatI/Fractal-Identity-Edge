package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting;


import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientTokenSettingServiceImpl implements ClientTokenSettingService {

    @Override
    @Transactional
    public ClientTokenSetting create(Long clientId, ClientTokenSettingRequest dto) {
        return null;
    }

    @Override
    public List<ClientTokenSetting> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientTokenSetting findByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientTokenSetting findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientTokenSetting update(Long clientId, Long id, ClientTokenSettingRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }

    @Override
    public ClientTokenSettingResponse toDTO(ClientTokenSetting entity) {
        return null;
    }

    @Override
    public ClientTokenSetting toEntity(ClientTokenSettingRequest dto) {
        return null;
    }
}
