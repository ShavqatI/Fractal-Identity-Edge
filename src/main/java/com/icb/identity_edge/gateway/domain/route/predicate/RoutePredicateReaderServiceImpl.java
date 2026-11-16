package com.icb.identity_edge.gateway.domain.route.predicate;

import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * The gateway has no endpoint that reads a predicate by its id alone (route.yml only has
 * {@code /route/{routeId}/predicate/{id}}), so this signals {@link UnsupportedOperationException}; use
 * {@link RoutePredicateService#findById(Long, Long)}.
 */
@Service
class RoutePredicateReaderServiceImpl implements RoutePredicateReaderService {

    @Override
    public Mono<RoutePredicateResponse> findById(Long id) {
        return Mono.error(new UnsupportedOperationException(
                "No gateway endpoint reads a predicate without its route id; use RoutePredicateService.findById"));
    }
}
