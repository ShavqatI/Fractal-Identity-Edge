package com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type;

import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayClientAuthorizationGrantTypeServiceImpl implements ClientAuthorizationGrantTypeService {

    @Override
    @Transactional
    public Mono<ClientAuthorizationGrantTypeResponse> create(Long clientId, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<ClientAuthorizationGrantTypeResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientAuthorizationGrantTypeResponse> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<ClientAuthorizationGrantTypeResponse> update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }
}
