package com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto;

import java.time.LocalDateTime;

public record ClientSettingResponse(
        Long id,
        boolean authorizationConsent,
        String jwkSetUrl,
        boolean proofKey,
        LocalDateTime createdDate
) {
}
