package com.icb.identity_edge.gateway.domain.route.filter;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteFilterService {

    Mono<RouteFilter> create(Long routeId, RouteFilterRequest dto);
    Flux<RouteFilter> findAllByRouteId(Long routeId);
    Mono<RouteFilter> findById(Long routeId, Long id);
    Mono<RouteFilter> update(Long routeId, Long id, RouteFilterRequest dto);
    Mono<Void> delete(Long routeId, Long id);
    Mono<RouteFilterResponse> toDTO(RouteFilter routeFilter);

}
