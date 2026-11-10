package com.icb.identity_edge.gateway.domain.route.type.dto;

import java.time.LocalDateTime;

public record RouteTypeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
