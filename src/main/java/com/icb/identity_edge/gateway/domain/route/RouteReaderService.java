package com.icb.identity_edge.gateway.domain.route;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;

public interface RouteReaderService {

    Flux<RouteResponse> findAll();
    Mono<RouteResponse> findById(Long id);

}
