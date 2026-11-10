package com.icb.identity_edge.gateway.domain.route.type;

import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeRequest;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class RouteTypeServiceImpl implements RouteTypeService {

    @Override
    public Mono<RouteType> create(RouteTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<RouteType> findAll() {
        return null;
    }

    @Override
    public Mono<RouteType> findById(Long id) {
        return null;
    }

    @Override
    public Mono<RouteType> findByName(String name) {
        return null;
    }

    @Override
    public Mono<RouteType> update(Long id, RouteTypeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<RouteTypeResponse> toDTO(RouteType routeType) {
        return null;
    }
}
