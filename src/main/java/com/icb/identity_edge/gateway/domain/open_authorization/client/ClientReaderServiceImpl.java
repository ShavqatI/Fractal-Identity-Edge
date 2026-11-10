package com.icb.identity_edge.gateway.domain.open_authorization.client;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.ClientResponse;

@Service
class ClientReaderServiceImpl implements ClientReaderService {

    @Override
    public Flux<ClientResponse> findAll() {
        return null;
    }

    @Override
    public Mono<ClientResponse> findByClientId(String clientId) {
        return null;
    }

    @Override
    public Mono<ClientResponse> findById(Long id) {
        return null;
    }
}
