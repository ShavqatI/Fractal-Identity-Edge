package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri;

import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientRedirectUriService {

    Mono<ClientRedirectUriResponse> create(Long clientId, ClientRedirectUriRequest dto);
    Mono<ClientRedirectUriResponse> findById(Long clientId, Long id);
    Flux<ClientRedirectUriResponse> findAllByClientId(Long clientId);
    Flux<ClientRedirectUriResponse> findAllByClientIdAndType(Long clientId, RedirectUriType type);

    Mono<ClientRedirectUriResponse> update(Long clientId, Long id, ClientRedirectUriRequest dto);

    Mono<Void> delete(Long clientId, Long id);

}
