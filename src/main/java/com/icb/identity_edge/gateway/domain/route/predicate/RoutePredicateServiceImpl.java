package com.icb.identity_edge.gateway.domain.route.predicate;

import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class RoutePredicateServiceImpl implements RoutePredicateService {

    @Override
    @Transactional
    public Mono<RoutePredicate> create(Long routeId, RoutePredicateRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<RoutePredicate> findAllByRouteId(Long routeId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<RoutePredicate> findById(Long routeId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<RoutePredicate> update(Long routeId, Long id, RoutePredicateRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long routeId, Long id) {
        return null;
    }

    @Override
    public Mono<RoutePredicateResponse> toDTO(RoutePredicate entity) {
        return null;
    }
}
