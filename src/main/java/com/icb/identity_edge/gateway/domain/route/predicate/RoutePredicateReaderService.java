package com.icb.identity_edge.gateway.domain.route.predicate;

import reactor.core.publisher.Mono;

public interface RoutePredicateReaderService {

    Mono<RoutePredicate> findById(Long id);
}
