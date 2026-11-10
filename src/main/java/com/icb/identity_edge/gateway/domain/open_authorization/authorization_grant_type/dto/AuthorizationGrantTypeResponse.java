package com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto;

import java.time.LocalDateTime;

public record AuthorizationGrantTypeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
