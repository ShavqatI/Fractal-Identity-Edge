package com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method;


import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientAuthenticationMethodServiceImpl implements ClientAuthenticationMethodService {

    @Override
    @Transactional
    public Mono<ClientAuthenticationMethod> create(Long clientId, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public Flux<ClientAuthenticationMethod> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientAuthenticationMethod> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<ClientAuthenticationMethod> update(Long clientId, Long id, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientAuthenticationMethodResponse> toDTO(ClientAuthenticationMethod entity) {
        return null;
    }
}
