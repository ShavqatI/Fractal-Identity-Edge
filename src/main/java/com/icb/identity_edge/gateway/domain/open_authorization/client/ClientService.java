package com.icb.identity_edge.gateway.domain.open_authorization.client;

import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.*;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientService {

    Mono<Client> create(ClientRequest dto);
    Mono<Client>  update(Long id,ClientRequest dto);
    Flux<Client> findAll();
    Mono<Client> findByClientId(String clientId);
    Mono<Client> findById(Long id);
    ClientRegistration toClientRegistration(Client client);
    Mono<Void> delete(Long id);

    Mono<Void> resetSecret(Long id, ResetSecretRequest dto);
    Mono<Void>  changeSecret(Long id, ChangeSecretRequest dto);

    Mono<ClientResponse> toDTO(Client client);
    Mono<ClientCompactResponse> toCompactDTO(Client client);
}
