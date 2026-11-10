package com.icb.identity_edge.gateway.domain.route.predicate.type;

import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PredicateTypeService {

    Mono<PredicateTypeResponse> create(PredicateTypeRequest dto);
    Mono<PredicateTypeResponse> findByName(String name);
    Mono<PredicateTypeResponse> findById(Long id);
    Flux<PredicateTypeResponse> findAll();
    Mono<PredicateTypeResponse> update(Long id, PredicateTypeRequest dto);
    Mono<Void> delete(Long id);
}
