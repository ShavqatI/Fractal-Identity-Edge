package com.icb.identity_edge.gateway.domain.route.dto;

import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public record RouteCompactResponse(
        Long id,
        String pathPattern,
        String uri,
        String rewritePath,
        Boolean enabled,
        Integer priority,
        @Nullable RouteTypeResponse routeType,
        LocalDateTime createdDate
) {
}
