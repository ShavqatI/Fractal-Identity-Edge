package com.icb.identity_edge.gateway.domain.route.predicate.dto;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;

import java.util.List;

public record RoutePredicateRequest(
        Long predicateTypeId,
        List<PredicateParamRequest> params

) {
}
