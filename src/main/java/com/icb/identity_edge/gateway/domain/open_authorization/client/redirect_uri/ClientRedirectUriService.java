package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri;


import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientRedirectUriService {

    Mono<ClientRedirectUri> create(Long clientId, ClientRedirectUriRequest dto);
    Mono<ClientRedirectUri> findById(Long clientId, Long id);
    Flux<ClientRedirectUri> findAllByClientId(Long clientId);
    Flux<ClientRedirectUri> findAllByClientIdAndType(Long clientId, RedirectUriType type);

    Mono<ClientRedirectUri> update(Long clientId, Long id, ClientRedirectUriRequest dto);

    Mono<Void> delete(Long clientId, Long id);

    Mono<ClientRedirectUriResponse> toDTO(ClientRedirectUri entity);
}
