package com.icb.identity_edge.gateway.domain.route.predicate;

import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RoutePredicateService {

    Mono<RoutePredicate> create(Long routeId, RoutePredicateRequest dto);
    Flux<RoutePredicate> findAllByRouteId(Long routeId);
    Mono<RoutePredicate> findById(Long routeId, Long id);
    Mono<RoutePredicate> update(Long routeId, Long id, RoutePredicateRequest dto);
    Mono<Void> delete(Long routeId, Long id);
    Mono<RoutePredicateResponse> toDTO(RoutePredicate routePredicate);
}
