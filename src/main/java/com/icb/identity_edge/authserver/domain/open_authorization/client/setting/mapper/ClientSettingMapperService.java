package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ClientSetting;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;

public interface ClientSettingMapperService {

    ClientSetting toEntity(ClientSettingRequest dto);
    ClientSetting toEntity(ClientSetting entity, ClientSettingRequest dto);
    ClientSettingResponse toDTO(ClientSetting entity);
    }
