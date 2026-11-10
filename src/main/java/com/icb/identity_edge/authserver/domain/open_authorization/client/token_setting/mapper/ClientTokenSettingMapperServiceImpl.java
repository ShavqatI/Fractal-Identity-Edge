package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import org.springframework.stereotype.Service;

@Service
class ClientTokenSettingMapperServiceImpl implements ClientTokenSettingMapperService {

    @Override
    public ClientTokenSettingResponse toEntity(ClientTokenSettingRequest dto) {
        return null;
    }
}
