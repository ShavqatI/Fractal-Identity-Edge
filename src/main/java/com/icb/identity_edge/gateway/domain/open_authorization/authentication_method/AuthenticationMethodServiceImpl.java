package com.icb.identity_edge.gateway.domain.open_authorization.authentication_method;


import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class AuthenticationMethodServiceImpl implements AuthenticationMethodService {

    @Override
    public Mono<AuthenticationMethod> create(AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public Flux<AuthenticationMethod> findAll() {
        return null;
    }

    @Override
    public Mono<AuthenticationMethod> findById(Long id) {
        return null;
    }

    @Override
    public Mono<AuthenticationMethod> findByName(String name) {
        return null;
    }

    @Override
    public Mono<AuthenticationMethod> update(Long id, AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<AuthenticationMethodResponse> toDTO(AuthenticationMethod authenticationMethod) {
        return null;
    }
}
