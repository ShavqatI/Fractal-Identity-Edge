package com.icb.identity_edge.authserver.domain.open_authorization.scope.dto;

import java.time.LocalDateTime;

public record ScopeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
