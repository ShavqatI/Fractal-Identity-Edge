package com.icb.identity_edge.gateway.domain.open_authorization.scope;

import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayScopeServiceImpl implements ScopeService {

    @Override
    public Mono<ScopeResponse> create(ScopeRequest dto) {
        return null;
    }

    @Override
    public Flux<ScopeResponse> findAll() {
        return null;
    }

    @Override
    public Mono<ScopeResponse> findById(Long id) {
        return null;
    }

    @Override
    public Mono<ScopeResponse> findByName(String name) {
        return null;
    }

    @Override
    public Mono<ScopeResponse> update(Long id, ScopeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }
}
