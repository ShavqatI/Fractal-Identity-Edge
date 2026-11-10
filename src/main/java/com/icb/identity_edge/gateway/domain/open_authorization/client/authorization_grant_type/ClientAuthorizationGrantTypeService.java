package com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type;


import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientAuthorizationGrantTypeService {


    Mono<ClientAuthorizationGrantType> create(Long clientId, ClientAuthorizationGrantTypeRequest dto);
    Flux<ClientAuthorizationGrantType> findAllByClientId(Long clientId);
    Mono<ClientAuthorizationGrantType> findById(Long clientId, Long id);
    Mono<ClientAuthorizationGrantType> update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto);
    Mono<Void> delete(Long clientId, Long id);
    Mono<ClientAuthorizationGrantTypeResponse> toDTO(ClientAuthorizationGrantType entity);
}
