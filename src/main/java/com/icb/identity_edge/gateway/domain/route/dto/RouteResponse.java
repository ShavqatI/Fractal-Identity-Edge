package com.icb.identity_edge.gateway.domain.route.dto;


import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;

import java.time.LocalDateTime;
import java.util.List;

public record RouteResponse(
        Long id,
        String pathPattern,
        String uri,
        String rewritePath,
        Boolean enabled,
        Integer priority,
        List<RouteFilterResponse> filters,
        List<RoutePredicateResponse> predicates,
        LocalDateTime createdDate
) { }
