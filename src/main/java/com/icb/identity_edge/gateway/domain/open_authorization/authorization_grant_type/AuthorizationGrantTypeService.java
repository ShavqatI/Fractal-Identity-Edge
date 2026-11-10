package com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AuthorizationGrantTypeService {

    Mono<AuthorizationGrantTypeResponse> create(AuthorizationGrantTypeRequest dto);
    Flux<AuthorizationGrantTypeResponse> findAll();
    Mono<AuthorizationGrantTypeResponse> findById(Long id);
    Mono<AuthorizationGrantTypeResponse> findByName(String name);
    Mono<AuthorizationGrantTypeResponse> update(Long id, AuthorizationGrantTypeRequest dto);
    Mono<Void> delete(Long id);
}
