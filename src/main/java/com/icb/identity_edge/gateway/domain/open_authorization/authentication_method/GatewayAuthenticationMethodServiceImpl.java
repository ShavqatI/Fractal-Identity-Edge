package com.icb.identity_edge.gateway.domain.open_authorization.authentication_method;

import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayAuthenticationMethodServiceImpl implements AuthenticationMethodService {

    @Override
    public Mono<AuthenticationMethodResponse> create(AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public Flux<AuthenticationMethodResponse> findAll() {
        return null;
    }

    @Override
    public Mono<AuthenticationMethodResponse> findById(Long id) {
        return null;
    }

    @Override
    public Mono<AuthenticationMethodResponse> findByName(String name) {
        return null;
    }

    @Override
    public Mono<AuthenticationMethodResponse> update(Long id, AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }
}
