package com.icb.identity_edge.gateway.domain.route.filter;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteFilterService {

    Mono<RouteFilterResponse> create(Long routeId, RouteFilterRequest dto);
    Flux<RouteFilterResponse> findAllByRouteId(Long routeId);
    Mono<RouteFilterResponse> findById(Long routeId, Long id);
    Mono<RouteFilterResponse> update(Long routeId, Long id, RouteFilterRequest dto);
    Mono<Void> delete(Long routeId, Long id);

}
