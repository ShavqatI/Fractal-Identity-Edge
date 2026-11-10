package com.icb.identity_edge.gateway.domain.cors.dto;

public record CorsConfigRequest(
        String origin,
        boolean active

) {
}
