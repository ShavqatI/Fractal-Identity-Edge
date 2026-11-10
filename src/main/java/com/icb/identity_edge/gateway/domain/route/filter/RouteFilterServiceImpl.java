package com.icb.identity_edge.gateway.domain.route.filter;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class RouteFilterServiceImpl implements RouteFilterService {

    @Override
    @Transactional
    public Mono<RouteFilterResponse> create(Long routeId, RouteFilterRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<RouteFilterResponse> findAllByRouteId(Long routeId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<RouteFilterResponse> findById(Long routeId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<RouteFilterResponse> update(Long routeId, Long id, RouteFilterRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long routeId, Long id) {
        return null;
    }
}
