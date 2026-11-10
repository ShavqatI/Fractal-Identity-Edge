package com.icb.identity_edge.gateway.domain.open_authorization.scope;


import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ScopeService {

    Mono<Scope> create(ScopeRequest dto);
    Flux<Scope> findAll();
    Mono<Scope> findById(Long id);
    Mono<Scope> findByName(String name);
    Mono<Scope> update(Long id, ScopeRequest dto);
    Mono<Void> delete(Long id);
    Mono<ScopeResponse> toDTO(Scope scope);
}
