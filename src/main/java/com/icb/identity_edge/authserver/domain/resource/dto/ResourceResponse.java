package com.icb.identity_edge.authserver.domain.resource.dto;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public record ResourceResponse(
        Long id,
        String name,
        String url,
        // Not returned by older authorization-server builds (e.g. the current dev server).
        @Nullable String httpMethod,
        LocalDateTime createdDate
) {
}
