package com.icb.identity_edge.gateway.domain.open_authorization.client;


import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientReaderService {

    Flux<Client> findAll();
    Mono<Client>  findByClientId(String clientId);
    Mono<Client> findById(Long id);


}
