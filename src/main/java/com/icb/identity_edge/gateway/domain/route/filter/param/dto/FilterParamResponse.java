package com.icb.identity_edge.gateway.domain.route.filter.param.dto;

import java.time.LocalDateTime;

public record FilterParamResponse(
        Long id,
        String key,
        String value,
        LocalDateTime createdDate
) {
}
