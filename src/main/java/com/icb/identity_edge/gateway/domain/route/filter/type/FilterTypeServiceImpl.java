package com.icb.identity_edge.gateway.domain.route.filter.type;

import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class FilterTypeServiceImpl implements FilterTypeService {

    @Override
    public Mono<FilterTypeResponse> create(FilterTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<FilterTypeResponse> findAll() {
        return null;
    }

    @Override
    public Mono<FilterTypeResponse> findById(Long id) {
        return null;
    }

    @Override
    public Mono<FilterTypeResponse> findByName(String name) {
        return null;
    }

    @Override
    public Mono<FilterTypeResponse> update(Long id, FilterTypeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }
}
