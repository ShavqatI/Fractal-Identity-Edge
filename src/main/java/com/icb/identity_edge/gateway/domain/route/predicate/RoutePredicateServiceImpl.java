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
    public Mono<RoutePredicateResponse> create(Long routeId, RoutePredicateRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<RoutePredicateResponse> findAllByRouteId(Long routeId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<RoutePredicateResponse> findById(Long routeId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<RoutePredicateResponse> update(Long routeId, Long id, RoutePredicateRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long routeId, Long id) {
        return null;
    }
}
