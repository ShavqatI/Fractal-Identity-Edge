package com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type;

import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientAuthorizationGrantTypeService {

    Mono<ClientAuthorizationGrantTypeResponse> create(Long clientId, ClientAuthorizationGrantTypeRequest dto);
    Flux<ClientAuthorizationGrantTypeResponse> findAllByClientId(Long clientId);
    Mono<ClientAuthorizationGrantTypeResponse> findById(Long clientId, Long id);
    Mono<ClientAuthorizationGrantTypeResponse> update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto);
    Mono<Void> delete(Long clientId, Long id);
}
