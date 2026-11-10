package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto;

import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;

import java.time.LocalDateTime;

public record ClientTokenSettingResponse(
        Long id,
        TokenFormatResponse tokenFormat,
        long liveTime,
        LocalDateTime createdDate

) {
}
