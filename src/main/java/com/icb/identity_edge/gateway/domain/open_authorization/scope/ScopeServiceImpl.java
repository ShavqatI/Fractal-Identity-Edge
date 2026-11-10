package com.icb.identity_edge.gateway.domain.open_authorization.scope;


import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ScopeServiceImpl implements ScopeService {

    @Override
    public Mono<Scope> create(ScopeRequest dto) {
        return null;
    }

    @Override
    public Flux<Scope> findAll() {
        return null;
    }

    @Override
    public Mono<Scope> findById(Long id) {
        return null;
    }

    @Override
    public Mono<Scope> findByName(String name) {
        return null;
    }

    @Override
    public Mono<Scope> update(Long id, ScopeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<ScopeResponse> toDTO(Scope scope) {
        return null;
    }
}
