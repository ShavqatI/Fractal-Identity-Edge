package com.icb.identity_edge.gateway.domain.route;


import com.icb.identity_edge.gateway.domain.route.dto.RouteCompactResponse;
import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import org.springframework.cloud.gateway.route.RouteDefinition;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteService {

    Mono<Route> create(RouteRequest dto);
    Mono<Route> update(Long id,RouteRequest dto);
    Flux<Route> findAll();
    Flux<Route> findAllDelegated();
    Flux<Route> findAllM2M();
    Mono<Route> findById(Long id);
    Flux<RouteDefinition> toRouteDefinition();
    Mono<Void> delete(Long id);
    Mono<RouteResponse> toDTO(Route route);
    Mono<RouteCompactResponse> toCompactDTO(Route route);
    Flux<String> getRoutePredicateParamValues();

    Flux<String> getRoutePredicateParamValues(Flux<Route> routes);
}
