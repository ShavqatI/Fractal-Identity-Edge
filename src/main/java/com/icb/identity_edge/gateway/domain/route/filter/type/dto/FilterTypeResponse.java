package com.icb.identity_edge.gateway.domain.route.filter.type.dto;

import java.time.LocalDateTime;

public record FilterTypeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
