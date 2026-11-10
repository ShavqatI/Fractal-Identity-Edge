package com.icb.identity_edge.authserver.domain.authorization.permission.dto;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;

import java.time.LocalDateTime;

public record PermissionResponse(
        Long id,
        RoleResponse role,
        ResourceResponse resource,
        LocalDateTime createdDate
) {}
