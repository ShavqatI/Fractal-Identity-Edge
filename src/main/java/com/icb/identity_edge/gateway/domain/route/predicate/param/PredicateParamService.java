package com.icb.identity_edge.gateway.domain.route.predicate.param;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PredicateParamService {

    Mono<PredicateParamResponse> create(Long routePredicateId, PredicateParamRequest dto);
    Flux<PredicateParamResponse> findAllByRoutePredicateId(Long routePredicateId);
    Mono<PredicateParamResponse> findById(Long routePredicateId, Long id);
    Mono<PredicateParamResponse> update(Long routePredicateId, Long id, PredicateParamRequest dto);

    Mono<Void> delete(Long routePredicateId, Long id);

}
