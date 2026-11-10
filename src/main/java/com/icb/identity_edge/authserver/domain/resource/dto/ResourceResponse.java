package com.icb.identity_edge.authserver.domain.resource.dto;

import java.time.LocalDateTime;

public record ResourceResponse(
        Long id,
        String name,
        String url,
        String httpMethod,
        LocalDateTime createdDate
) {
}
