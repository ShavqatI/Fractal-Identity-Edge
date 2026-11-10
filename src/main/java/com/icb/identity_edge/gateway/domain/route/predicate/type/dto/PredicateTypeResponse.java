package com.icb.identity_edge.gateway.domain.route.predicate.type.dto;

import java.time.LocalDateTime;

public record PredicateTypeResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
