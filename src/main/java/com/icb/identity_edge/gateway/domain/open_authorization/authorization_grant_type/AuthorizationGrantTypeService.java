package com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type;


import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AuthorizationGrantTypeService {

    Mono<AuthorizationGrantType> create(AuthorizationGrantTypeRequest dto);
    Flux<AuthorizationGrantType> findAll();
    Mono<AuthorizationGrantType> findById(Long id);
    Mono<AuthorizationGrantType> findByName(String name);
    Mono<AuthorizationGrantType> update(Long id, AuthorizationGrantTypeRequest dto);
    Mono<Void> delete(Long id);
    Mono<AuthorizationGrantTypeResponse> toDTO(AuthorizationGrantType authorizationGrantType);
}
