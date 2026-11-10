package com.icb.identity_edge.gateway.domain.open_authorization.client.scope;

import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayClientScopeServiceImpl implements ClientScopeService {

    @Override
    @Transactional
    public Mono<ClientScopeResponse> create(Long clientId, ClientScopeRequest dto) {
        return null;
    }

    @Override
    public Flux<ClientScopeResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientScopeResponse> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientScopeResponse> update(Long clientId, Long id, ClientScopeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }
}
