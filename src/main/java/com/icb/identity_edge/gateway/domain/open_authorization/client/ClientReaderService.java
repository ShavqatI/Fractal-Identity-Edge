package com.icb.identity_edge.gateway.domain.open_authorization.client;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.ClientResponse;

public interface ClientReaderService {

    Flux<ClientResponse> findAll();
    Mono<ClientResponse>  findByClientId(String clientId);
    Mono<ClientResponse> findById(Long id);

}
