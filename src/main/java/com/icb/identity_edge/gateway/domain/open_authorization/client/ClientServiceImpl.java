package com.icb.identity_edge.gateway.domain.open_authorization.client;

import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.*;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientServiceImpl implements ClientService {

    @Override
    @Transactional
    public Mono<Client> create(ClientRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Client> update(Long id, ClientRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<Client> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Client> findByClientId(String clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Client> findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientRegistration toClientRegistration(Client client) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> resetSecret(Long id, ResetSecretRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> changeSecret(Long id, ChangeSecretRequest dto) {
        return null;
    }

    @Override
    public Mono<ClientResponse> toDTO(Client client) {
        return null;
    }

    @Override
    public Mono<ClientCompactResponse> toCompactDTO(Client client) {
        return null;
    }
}
