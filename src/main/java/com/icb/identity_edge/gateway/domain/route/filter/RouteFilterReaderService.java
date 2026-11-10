package com.icb.identity_edge.gateway.domain.route.filter;

import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;

public interface RouteFilterReaderService {

    Mono<RouteFilterResponse> findById(Long id);
}
