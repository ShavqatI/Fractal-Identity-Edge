package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto;

public record ClientTokenSettingRequest(
        Long tokenFormatId,
        long liveTime
) { }
