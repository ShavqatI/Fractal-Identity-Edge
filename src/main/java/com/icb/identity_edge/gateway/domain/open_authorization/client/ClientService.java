package com.icb.identity_edge.gateway.domain.open_authorization.client;

import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientService {

    Mono<ClientResponse> create(ClientRequest dto);
    Mono<ClientResponse>  update(Long id,ClientRequest dto);
    Flux<ClientResponse> findAll();
    Mono<ClientResponse> findByClientId(String clientId);
    Mono<ClientResponse> findById(Long id);
    Mono<Void> delete(Long id);

    Mono<Void> resetSecret(Long id, ResetSecretRequest dto);
    Mono<Void>  changeSecret(Long id, ChangeSecretRequest dto);

}
