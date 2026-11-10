package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto;

import java.time.LocalDateTime;

public record ClientSettingResponse(
        Long id,
        boolean proofKey,
        boolean authorizationConsent,
        String jwkSetUrl,
        LocalDateTime createdDate
) {
}
