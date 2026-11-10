package com.icb.identity_edge.gateway.domain.open_authorization.client.scope;

import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientScopeService {

    Flux<ClientScopeResponse> findAllByClientId(Long clientId);

    Mono<ClientScopeResponse> create(Long clientId, ClientScopeRequest dto);

    Mono<ClientScopeResponse> findById(Long clientId, Long id);

    Mono<ClientScopeResponse> update(Long clientId, Long id, ClientScopeRequest dto);

    Mono<Void> delete(Long clientId, Long id);
}
