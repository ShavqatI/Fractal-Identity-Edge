package com.icb.identity_edge.gateway.domain.route.filter;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * The gateway has no endpoint that reads a filter by its id alone (route.yml only has
 * {@code /route/{routeId}/filter/{id}}), so this signals {@link UnsupportedOperationException}; use
 * {@link RouteFilterService#findById(Long, Long)}.
 */
@Service
class RouteFilterReaderServiceImpl implements RouteFilterReaderService {

    @Override
    public Mono<RouteFilterResponse> findById(Long id) {
        return Mono.error(new UnsupportedOperationException(
                "No gateway endpoint reads a filter without its route id; use RouteFilterService.findById"));
    }
}
