package com.icb.identity_edge.gateway.domain.route.predicate;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;

@Service
class RoutePredicateReaderServiceImpl implements RoutePredicateReaderService {

    @Override
    public Mono<RoutePredicateResponse> findById(Long id) {
        return null;
    }
}
