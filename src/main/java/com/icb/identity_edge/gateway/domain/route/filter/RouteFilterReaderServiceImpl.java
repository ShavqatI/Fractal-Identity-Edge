package com.icb.identity_edge.gateway.domain.route.filter;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;


@Service
class RouteFilterReaderServiceImpl implements RouteFilterReaderService {

    @Override
    public Mono<RouteFilter> findById(Long id) {
        return null;
    }
}
