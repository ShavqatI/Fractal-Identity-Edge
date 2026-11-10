package com.icb.identity_edge.gateway.domain.route.filter;

import reactor.core.publisher.Mono;

public interface RouteFilterReaderService {

    Mono<RouteFilter> findById(Long id);
}
