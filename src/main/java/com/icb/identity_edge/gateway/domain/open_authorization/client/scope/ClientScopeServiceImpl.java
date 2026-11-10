package com.icb.identity_edge.gateway.domain.open_authorization.client.scope;


import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientScopeServiceImpl implements ClientScopeService {

    @Override
    @Transactional
    public Mono<ClientScope> create(Long clientId, ClientScopeRequest dto) {
        return null;
    }

    @Override
    public Flux<ClientScope> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientScope> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientScope> update(Long clientId, Long id, ClientScopeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientScopeResponse> toDTO(ClientScope entity) {
        return null;
    }
}
