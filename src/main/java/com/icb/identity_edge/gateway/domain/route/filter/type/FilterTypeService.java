package com.icb.identity_edge.gateway.domain.route.filter.type;

import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FilterTypeService {

    Mono<FilterTypeResponse> create(FilterTypeRequest dto);
    Mono<FilterTypeResponse> findByName(String name);
    Mono<FilterTypeResponse> findById(Long id);
    Flux<FilterTypeResponse> findAll();
    Mono<FilterTypeResponse> update(Long id,FilterTypeRequest dto);
    Mono<Void> delete(Long id);
}
