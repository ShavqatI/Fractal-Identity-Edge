package com.icb.identity_edge.gateway.security.permission.dto;

public record PermissionCheckResponse(
        boolean allowed,
        String reason
) {}