package com.icb.identity_edge.gateway.domain.route;

import com.icb.identity_edge.gateway.domain.route.dto.RouteCompactResponse;
import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class RouteServiceImpl implements RouteService {

    @Override
    @Transactional
    public Mono<Route> create(RouteRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Route> update(Long id, RouteRequest dto) {
        return null;
    }

    @Override
    public Flux<Route> findAll() {
        return null;
    }

    @Override
    public Flux<Route> findAllDelegated() {
        return null;
    }

    @Override
    public Flux<Route> findAllM2M() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Route> findById(Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<RouteResponse> toDTO(Route route) {
        return null;
    }

    @Override
    public Mono<RouteCompactResponse> toCompactDTO(Route route) {
        return null;
    }

    public Flux<RouteDefinition> toRouteDefinition() {
        return null;
    }

    @Override
    public Flux<String> getRoutePredicateParamValues() {
        return null;
    }

    @Override
    public Flux<String> getRoutePredicateParamValues(Flux<Route> routes) {
        return null;
    }
}
