package com.icb.identity_edge.gateway.domain.route.filter.type;

import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FilterTypeService {

    Mono<FilterType> create(FilterTypeRequest dto);
    Mono<FilterType> findByName(String name);
    Mono<FilterType> findById(Long id);
    Flux<FilterType> findAll();
    Mono<FilterType> update(Long id,FilterTypeRequest dto);
    Mono<Void> delete(Long id);
    Mono<FilterTypeResponse> toDTO(FilterType filterType);
}
