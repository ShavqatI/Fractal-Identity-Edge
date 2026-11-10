package com.icb.identity_edge.authserver.domain.authorization.role.dto;

import java.time.LocalDateTime;

public record RoleResponse(
        Long id,
        String code,
        String name,
        LocalDateTime createdDate,
        LocalDateTime updatedDate

) {
}
