package com.icb.identity_edge.gateway.domain.route.predicate.dto;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;

import java.time.LocalDateTime;
import java.util.List;

public record RoutePredicateResponse(
        Long id,
        PredicateTypeResponse predicateType,
        List<PredicateParamResponse> params,
        LocalDateTime createdDate


) {

}
