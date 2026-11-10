package com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayAuthorizationGrantTypeServiceImpl implements AuthorizationGrantTypeService {

    @Override
    public Mono<AuthorizationGrantTypeResponse> create(AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<AuthorizationGrantTypeResponse> findAll() {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> findById(Long id) {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> findByName(String name) {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> update(Long id, AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }
}
