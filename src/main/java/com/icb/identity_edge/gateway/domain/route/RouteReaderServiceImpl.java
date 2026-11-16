package com.icb.identity_edge.gateway.domain.route;

import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Read-only access to routes; the same gateway endpoints as {@link RouteService}.
 */
@Service
class RouteReaderServiceImpl implements RouteReaderService {

    private final RouteService routeService;

    RouteReaderServiceImpl(RouteService routeService) {
        this.routeService = routeService;
    }

    @Override
    public Flux<RouteResponse> findAll() {
        return routeService.findAll();
    }

    @Override
    public Mono<RouteResponse> findById(Long id) {
        return routeService.findById(id);
    }
}
