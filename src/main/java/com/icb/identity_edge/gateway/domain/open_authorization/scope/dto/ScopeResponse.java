package com.icb.identity_edge.gateway.domain.open_authorization.scope.dto;

import java.time.LocalDateTime;

public record ScopeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
