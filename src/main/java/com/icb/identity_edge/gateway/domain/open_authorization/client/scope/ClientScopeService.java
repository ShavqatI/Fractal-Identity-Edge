package com.icb.identity_edge.gateway.domain.open_authorization.client.scope;


import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientScopeService {

    Flux<ClientScope> findAllByClientId(Long clientId);

    Mono<ClientScope> create(Long clientId, ClientScopeRequest dto);

    Mono<ClientScope> findById(Long clientId, Long id);

    Mono<ClientScope> update(Long clientId, Long id, ClientScopeRequest dto);

    Mono<Void> delete(Long clientId, Long id);
    Mono<ClientScopeResponse> toDTO(ClientScope entity);
}
