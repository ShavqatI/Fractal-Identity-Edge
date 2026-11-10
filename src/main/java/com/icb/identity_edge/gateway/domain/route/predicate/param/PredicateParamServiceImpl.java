package com.icb.identity_edge.gateway.domain.route.predicate.param;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class PredicateParamServiceImpl implements PredicateParamService {

    @Override
    public Mono<PredicateParamResponse> create(Long routePredicateId, PredicateParamRequest dto) {
        return null;
    }

    @Override
    public Flux<PredicateParamResponse> findAllByRoutePredicateId(Long routePredicateId) {
        return null;
    }

    @Override
    public Mono<PredicateParamResponse> findById(Long routePredicateId, Long id) {
        return null;
    }

    @Override
    public Mono<PredicateParamResponse> update(Long routePredicateId, Long id, PredicateParamRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long routePredicateId, Long id) {
        return null;
    }
}
