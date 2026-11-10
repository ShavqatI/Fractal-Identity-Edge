package com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type;


import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientAuthorizationGrantTypeServiceImpl implements ClientAuthorizationGrantTypeService {

    @Override
    @Transactional
    public Mono<ClientAuthorizationGrantType> create(Long clientId, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public Flux<ClientAuthorizationGrantType> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientAuthorizationGrantType> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public Mono<ClientAuthorizationGrantType> update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientAuthorizationGrantTypeResponse> toDTO(ClientAuthorizationGrantType entity) {
        return null;
    }
}
