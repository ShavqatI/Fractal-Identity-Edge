package com.icb.identity_edge.gateway.domain.open_authorization.client;

import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayClientServiceImpl implements ClientService {

    @Override
    @Transactional
    public Mono<ClientResponse> create(ClientRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<ClientResponse> update(Long id, ClientRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ClientResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ClientResponse> findByClientId(String clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ClientResponse> findById(Long id) {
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
}
