package com.icb.identity_edge.gateway.domain.route.predicate;

import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;

public interface RoutePredicateReaderService {

    Mono<RoutePredicateResponse> findById(Long id);
}
