package com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto;

import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;

import java.time.LocalDateTime;

public record ScopePermissionResponse(
        Long id,
        ResourceResponse response,
        LocalDateTime createdDate
) {
}
