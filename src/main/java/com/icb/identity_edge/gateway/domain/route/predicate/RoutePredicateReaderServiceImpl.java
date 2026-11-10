package com.icb.identity_edge.gateway.domain.route.predicate;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;


@Service
class RoutePredicateReaderServiceImpl implements RoutePredicateReaderService {

    @Override
    public Mono<RoutePredicate> findById(Long id) {
        return null;
    }
}
