package com.icb.identity_edge.gateway.domain.route.predicate.type;

import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PredicateTypeService {

    Mono<PredicateType> create(PredicateTypeRequest dto);
    Mono<PredicateType> findByName(String name);
    Mono<PredicateType> findById(Long id);
    Flux<PredicateType> findAll();
    Mono<PredicateType> update(Long id, PredicateTypeRequest dto);
    Mono<Void> delete(Long id);
    Mono<PredicateTypeResponse> toDTO(PredicateType predicateType);
}
