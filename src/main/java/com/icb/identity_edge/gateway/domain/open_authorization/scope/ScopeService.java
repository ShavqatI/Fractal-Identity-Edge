package com.icb.identity_edge.gateway.domain.open_authorization.scope;

import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ScopeService {

    Mono<ScopeResponse> create(ScopeRequest dto);
    Flux<ScopeResponse> findAll();
    Mono<ScopeResponse> findById(Long id);
    Mono<ScopeResponse> findByName(String name);
    Mono<ScopeResponse> update(Long id, ScopeRequest dto);
    Mono<Void> delete(Long id);
}
