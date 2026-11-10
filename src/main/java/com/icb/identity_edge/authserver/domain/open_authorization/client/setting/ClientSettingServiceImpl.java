package com.icb.identity_edge.authserver.domain.open_authorization.client.setting;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientSettingServiceImpl implements ClientSettingService {

    @Override
    @Transactional
    public ClientSettingResponse create(Long clientId, ClientSettingRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientSettingResponse findByClientId(Long clientId) {
        return null;
    }

    @Override
    public List<ClientSettingResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientSettingResponse findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientSettingResponse update(Long clientId, Long id, ClientSettingRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }

    @Override
    public ClientSettingResponse toEntity(ClientSettingRequest dto) {
        return null;
    }
}
