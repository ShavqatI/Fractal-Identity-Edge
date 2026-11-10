package com.icb.identity_edge.authserver.domain.authorization.jwk.dto;

import java.time.LocalDateTime;

public record JwkResponse(
        Long id,
        String keyId,
        String publicKey,
        LocalDateTime createdDate,
        LocalDateTime updatedDate
) {
}
