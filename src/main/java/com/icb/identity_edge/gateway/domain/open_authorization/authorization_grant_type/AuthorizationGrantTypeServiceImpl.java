package com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class AuthorizationGrantTypeServiceImpl implements AuthorizationGrantTypeService {

    @Override
    public Mono<AuthorizationGrantType> create(AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<AuthorizationGrantType> findAll() {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantType> findById(Long id) {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantType> findByName(String name) {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantType> update(Long id, AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> toDTO(AuthorizationGrantType authorizationGrantType) {
        return null;
    }
}
