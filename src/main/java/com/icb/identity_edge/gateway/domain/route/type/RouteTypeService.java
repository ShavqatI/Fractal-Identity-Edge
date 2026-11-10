package com.icb.identity_edge.gateway.domain.route.type;

import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeRequest;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteTypeService {

    Mono<RouteType> create(RouteTypeRequest dto);
    Mono<RouteType> findByName(String name);
    Mono<RouteType> findById(Long id);
    Flux<RouteType> findAll();
    Mono<RouteType> update(Long id, RouteTypeRequest dto);
    Mono<Void> delete(Long id);
    Mono<RouteTypeResponse> toDTO(RouteType routeType);
}
