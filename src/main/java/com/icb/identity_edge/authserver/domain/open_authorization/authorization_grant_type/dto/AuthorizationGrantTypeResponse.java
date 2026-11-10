package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto;

import java.time.LocalDateTime;

public record AuthorizationGrantTypeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
