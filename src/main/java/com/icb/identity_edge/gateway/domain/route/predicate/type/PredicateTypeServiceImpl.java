package com.icb.identity_edge.gateway.domain.route.predicate.type;

import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class PredicateTypeServiceImpl implements PredicateTypeService {

    @Override
    public Mono<PredicateType> create(PredicateTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<PredicateType> findAll() {
        return null;
    }

    @Override
    public Mono<PredicateType> findById(Long id) {
        return null;
    }

    @Override
    public Mono<PredicateType> findByName(String name) {
        return null;
    }

    @Override
    public Mono<PredicateType> update(Long id, PredicateTypeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<PredicateTypeResponse> toDTO(PredicateType predicateType) {
        return null;
    }
}
