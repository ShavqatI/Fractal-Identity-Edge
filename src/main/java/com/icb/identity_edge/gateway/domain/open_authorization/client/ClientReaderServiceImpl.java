package com.icb.identity_edge.gateway.domain.open_authorization.client;


import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientReaderServiceImpl implements ClientReaderService {

    @Override
    public Flux<Client> findAll() {
        return null;
    }

    @Override
    public Mono<Client> findByClientId(String clientId) {
        return null;
    }

    @Override
    public Mono<Client> findById(Long id) {
        return null;
    }
}
