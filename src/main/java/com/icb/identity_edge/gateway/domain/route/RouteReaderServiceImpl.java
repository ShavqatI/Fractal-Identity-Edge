package com.icb.identity_edge.gateway.domain.route;


import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class RouteReaderServiceImpl implements RouteReaderService {

    @Override
    public Flux<Route> findAll() {
        return null;
    }

    @Override
    public Mono<Route> findById(Long id) {
        return null;
    }
}
