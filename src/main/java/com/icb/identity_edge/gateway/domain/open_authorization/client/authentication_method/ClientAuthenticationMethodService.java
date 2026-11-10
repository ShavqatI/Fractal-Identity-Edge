package com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method;


import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientAuthenticationMethodService {

    Mono<ClientAuthenticationMethod> create(Long clientId, ClientAuthenticationMethodRequest dto);
    Flux<ClientAuthenticationMethod> findAllByClientId(Long clientId);
    Mono<ClientAuthenticationMethod> findById(Long clientId, Long id);
    Mono<ClientAuthenticationMethod> update(Long clientId, Long id, ClientAuthenticationMethodRequest dto);
    Mono<Void> delete(Long clientId, Long id);
    Mono<ClientAuthenticationMethodResponse> toDTO(ClientAuthenticationMethod authenticationMethod);
}
