package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ClientSetting;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import org.springframework.stereotype.Service;

@Service
class ClientSettingMapperServiceImpl implements ClientSettingMapperService {

    @Override
    public ClientSetting toEntity(ClientSettingRequest dto) {
        return null;
    }

    @Override
    public ClientSetting toEntity(ClientSetting entity, ClientSettingRequest dto) {
        return null;
    }

    @Override
    public ClientSettingResponse toDTO(ClientSetting entity) {
        return null;
    }
}
