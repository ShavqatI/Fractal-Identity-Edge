package com.icb.identity_edge.authserver.domain.authorization.permission.dto;

public record PermissionRequest(
        Long roleId,
        Long resourceId
) {}
