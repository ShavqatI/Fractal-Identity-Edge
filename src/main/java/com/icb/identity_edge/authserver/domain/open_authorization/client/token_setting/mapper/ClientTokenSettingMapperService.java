package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;

public interface ClientTokenSettingMapperService {

    ClientTokenSettingResponse toEntity(ClientTokenSettingRequest dto);
    }
