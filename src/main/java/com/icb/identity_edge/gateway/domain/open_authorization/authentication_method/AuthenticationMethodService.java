package com.icb.identity_edge.gateway.domain.open_authorization.authentication_method;


import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AuthenticationMethodService {

    Mono<AuthenticationMethod> create(AuthenticationMethodRequest dto);
    Flux<AuthenticationMethod> findAll();
    Mono<AuthenticationMethod> findById(Long id);
    Mono<AuthenticationMethod> findByName(String name);
    Mono<AuthenticationMethod> update(Long id, AuthenticationMethodRequest dto);
    Mono<Void> delete(Long id);
    Mono<AuthenticationMethodResponse> toDTO(AuthenticationMethod authenticationMethod);

}
