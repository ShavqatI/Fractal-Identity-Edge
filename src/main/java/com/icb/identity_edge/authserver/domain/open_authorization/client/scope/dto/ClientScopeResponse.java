package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;

import java.time.LocalDateTime;

public record ClientScopeResponse(
        Long id,
        ScopeResponse scope,
        LocalDateTime createdDate
) {
}
