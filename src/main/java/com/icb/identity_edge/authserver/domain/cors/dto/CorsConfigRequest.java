package com.icb.identity_edge.authserver.domain.cors.dto;

public record CorsConfigRequest(
        String origin,
        boolean active
) {
}
