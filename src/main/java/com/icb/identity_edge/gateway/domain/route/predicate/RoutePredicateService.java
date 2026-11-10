package com.icb.identity_edge.gateway.domain.route.predicate;

import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RoutePredicateService {

    Mono<RoutePredicateResponse> create(Long routeId, RoutePredicateRequest dto);
    Flux<RoutePredicateResponse> findAllByRouteId(Long routeId);
    Mono<RoutePredicateResponse> findById(Long routeId, Long id);
    Mono<RoutePredicateResponse> update(Long routeId, Long id, RoutePredicateRequest dto);
    Mono<Void> delete(Long routeId, Long id);
}
