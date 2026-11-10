package com.icb.identity_edge.gateway.domain.route.filter.param;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FilterParamService {

    Mono<FilterParam> create(Long routeFilterId, FilterParamRequest dto);
    Flux<FilterParam> findAllByRouteFilterId(Long routeFilterId);
    Mono<FilterParam> findById(Long routeFilterId, Long id);
    Mono<FilterParam> update(Long routeFilterId, Long id, FilterParamRequest dto);

    Mono<Void> delete(Long routeFilterId, Long id);

    Mono<FilterParamResponse> toDTO(FilterParam entity);


}
