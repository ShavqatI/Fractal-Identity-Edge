package com.icb.identity_edge.authserver.domain.authorization.user.role.dto;


import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;

import java.time.LocalDateTime;

public record UserRoleResponse(
        Long id,
        RoleResponse role,
        LocalDateTime createdDate,
        LocalDateTime updatedDate

) {
}
