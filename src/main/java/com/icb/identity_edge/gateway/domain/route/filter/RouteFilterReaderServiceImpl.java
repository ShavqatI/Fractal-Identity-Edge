package com.icb.identity_edge.gateway.domain.route.filter;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;

@Service
class RouteFilterReaderServiceImpl implements RouteFilterReaderService {

    @Override
    public Mono<RouteFilterResponse> findById(Long id) {
        return null;
    }
}
