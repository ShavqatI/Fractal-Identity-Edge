package com.icb.identity_edge.gateway.domain.route.filter.param;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FilterParamService {

    Mono<FilterParamResponse> create(Long routeFilterId, FilterParamRequest dto);
    Flux<FilterParamResponse> findAllByRouteFilterId(Long routeFilterId);
    Mono<FilterParamResponse> findById(Long routeFilterId, Long id);
    Mono<FilterParamResponse> update(Long routeFilterId, Long id, FilterParamRequest dto);

    Mono<Void> delete(Long routeFilterId, Long id);

}
