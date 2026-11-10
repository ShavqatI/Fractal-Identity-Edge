package com.icb.identity_edge.gateway.domain.route.dto;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;

import java.util.List;

public record RouteRequest(
        String uri,
        Boolean enabled,
        Integer priority,
        List<RouteFilterRequest> filters,
        List<RoutePredicateRequest> predicates
) {}