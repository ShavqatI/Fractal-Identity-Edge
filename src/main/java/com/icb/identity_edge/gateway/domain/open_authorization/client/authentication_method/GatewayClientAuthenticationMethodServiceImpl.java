package com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method;

import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayClientAuthenticationMethodServiceImpl implements ClientAuthenticationMethodService {

    @Override
    @Transactional
    public Mono<ClientAuthenticationMethodResponse> create(Long clientId, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public Flux<ClientAuthenticationMethodResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientAuthenticationMethodResponse> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<ClientAuthenticationMethodResponse> update(Long clientId, Long id, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }
}
