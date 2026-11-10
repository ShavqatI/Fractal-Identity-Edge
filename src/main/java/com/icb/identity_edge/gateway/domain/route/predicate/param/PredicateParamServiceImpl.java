package com.icb.identity_edge.gateway.domain.route.predicate.param;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class PredicateParamServiceImpl implements PredicateParamService {

    @Override
    public Mono<PredicateParam> create(Long routePredicateId, PredicateParamRequest dto) {
        return null;
    }

    @Override
    public Flux<PredicateParam> findAllByRoutePredicateId(Long routePredicateId) {
        return null;
    }

    @Override
    public Mono<PredicateParam> findById(Long routePredicateId, Long id) {
        return null;
    }

    @Override
    public Mono<PredicateParam> update(Long routePredicateId, Long id, PredicateParamRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long routePredicateId, Long id) {
        return null;
    }

    @Override
    public Mono<PredicateParamResponse> toDTO(PredicateParam entity) {
        return null;
    }
}
