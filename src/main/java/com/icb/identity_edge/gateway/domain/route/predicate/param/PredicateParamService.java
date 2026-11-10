package com.icb.identity_edge.gateway.domain.route.predicate.param;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PredicateParamService {

    Mono<PredicateParam> create(Long routePredicateId, PredicateParamRequest dto);
    Flux<PredicateParam> findAllByRoutePredicateId(Long routePredicateId);
    Mono<PredicateParam> findById(Long routePredicateId, Long id);
    Mono<PredicateParam> update(Long routePredicateId, Long id, PredicateParamRequest dto);

    Mono<Void> delete(Long routePredicateId, Long id);

    Mono<PredicateParamResponse> toDTO(PredicateParam entity);
}
