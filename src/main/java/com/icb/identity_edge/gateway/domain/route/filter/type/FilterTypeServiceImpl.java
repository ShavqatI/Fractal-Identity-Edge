package com.icb.identity_edge.gateway.domain.route.filter.type;

import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class FilterTypeServiceImpl implements FilterTypeService {

    @Override
    public Mono<FilterType> create(FilterTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<FilterType> findAll() {
        return null;
    }

    @Override
    public Mono<FilterType> findById(Long id) {
        return null;
    }

    @Override
    public Mono<FilterType> findByName(String name) {
        return null;
    }

    @Override
    public Mono<FilterType> update(Long id, FilterTypeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<FilterTypeResponse> toDTO(FilterType filterType) {
        return null;
    }
}
