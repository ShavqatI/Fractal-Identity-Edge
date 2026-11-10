package com.icb.identity_edge.gateway.domain.cors.dto;

import java.time.LocalDateTime;

public record CorsConfigResponse(
        Long id,
        String origin,
        boolean active,
        LocalDateTime createdDate
) {
}
