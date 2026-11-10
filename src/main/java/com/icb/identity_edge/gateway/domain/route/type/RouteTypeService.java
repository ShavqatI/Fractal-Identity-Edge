package com.icb.identity_edge.gateway.domain.route.type;

import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeRequest;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteTypeService {

    Mono<RouteTypeResponse> create(RouteTypeRequest dto);
    Mono<RouteTypeResponse> findByName(String name);
    Mono<RouteTypeResponse> findById(Long id);
    Flux<RouteTypeResponse> findAll();
    Mono<RouteTypeResponse> update(Long id, RouteTypeRequest dto);
    Mono<Void> delete(Long id);
}
