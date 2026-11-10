package com.icb.identity_edge.gateway.domain.route;


import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RouteReaderService {

    Flux<Route> findAll();
    Mono<Route> findById(Long id);


}
