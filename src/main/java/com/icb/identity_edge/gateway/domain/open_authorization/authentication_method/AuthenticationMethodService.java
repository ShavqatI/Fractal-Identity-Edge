package com.icb.identity_edge.gateway.domain.open_authorization.authentication_method;

import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AuthenticationMethodService {

    Mono<AuthenticationMethodResponse> create(AuthenticationMethodRequest dto);
    Flux<AuthenticationMethodResponse> findAll();
    Mono<AuthenticationMethodResponse> findById(Long id);
    Mono<AuthenticationMethodResponse> findByName(String name);
    Mono<AuthenticationMethodResponse> update(Long id, AuthenticationMethodRequest dto);
    Mono<Void> delete(Long id);

}
