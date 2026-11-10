package com.icb.identity_edge.gateway.domain.route;

import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import org.springframework.cloud.gateway.route.RouteDefinition;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteService {

    Mono<RouteResponse> create(RouteRequest dto);
    Mono<RouteResponse> update(Long id,RouteRequest dto);
    Flux<RouteResponse> findAll();
    Flux<RouteResponse> findAllDelegated();
    Flux<RouteResponse> findAllM2M();
    Mono<RouteResponse> findById(Long id);
    Flux<RouteDefinition> toRouteDefinition();
    Mono<Void> delete(Long id);
    Flux<String> getRoutePredicateParamValues();

}
