package com.icb.identity_edge.gateway.domain.route.predicate.param.dto;

import java.time.LocalDateTime;

public record PredicateParamResponse(
         Long id,
         String key,
         String value,
         LocalDateTime createdDate
) {
}
