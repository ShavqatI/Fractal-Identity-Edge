package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import org.springframework.stereotype.Service;

@Service
class ClientSettingMapperServiceImpl implements ClientSettingMapperService {

    @Override
    public ClientSettingResponse toEntity(ClientSettingRequest dto) {
        return null;
    }
}
