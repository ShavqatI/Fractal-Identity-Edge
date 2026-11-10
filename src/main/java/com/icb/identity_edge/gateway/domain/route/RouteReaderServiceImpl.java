package com.icb.identity_edge.gateway.domain.route;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;

@Service
class RouteReaderServiceImpl implements RouteReaderService {

    @Override
    public Flux<RouteResponse> findAll() {
        return null;
    }

    @Override
    public Mono<RouteResponse> findById(Long id) {
        return null;
    }
}
