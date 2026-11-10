package com.icb.identity_edge.gateway.domain.route.dto;

import java.time.LocalDateTime;

public record RouteCompactResponse(
        Long id,
        String pathPattern,
        String uri,
        String rewritePath,
        Boolean enabled,
        Integer priority,
        LocalDateTime createdDate
) {
}
