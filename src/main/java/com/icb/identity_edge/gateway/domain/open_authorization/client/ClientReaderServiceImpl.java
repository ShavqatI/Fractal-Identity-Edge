package com.icb.identity_edge.gateway.domain.open_authorization.client;

import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.ClientResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Read-only access to gateway clients; the same endpoints as {@link ClientService}.
 */
@Service
class ClientReaderServiceImpl implements ClientReaderService {

    private final ClientService clientService;

    ClientReaderServiceImpl(ClientService clientService) {
        this.clientService = clientService;
    }

    @Override
    public Flux<ClientResponse> findAll() {
        return clientService.findAll();
    }

    @Override
    public Mono<ClientResponse> findByClientId(String clientId) {
        return clientService.findByClientId(clientId);
    }

    @Override
    public Mono<ClientResponse> findById(Long id) {
        return clientService.findById(id);
    }
}
