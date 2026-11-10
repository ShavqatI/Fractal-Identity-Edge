package com.icb.identity_edge.gateway.domain.route.filter.param;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class FilterParamServiceImpl implements FilterParamService {

    @Override
    public Mono<FilterParam> create(Long routeFilterId, FilterParamRequest dto) {
        return null;
    }

    @Override
    public Flux<FilterParam> findAllByRouteFilterId(Long routeFilterId) {
        return null;
    }

    @Override
    public Mono<FilterParam> findById(Long routeFilterId, Long id) {
        return null;
    }

    @Override
    public Mono<FilterParam> update(Long routeFilterId, Long id, FilterParamRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long routeFilterId, Long id) {
        return null;
    }

    @Override
    public Mono<FilterParamResponse> toDTO(FilterParam entity) {
        return null;
    }
}
