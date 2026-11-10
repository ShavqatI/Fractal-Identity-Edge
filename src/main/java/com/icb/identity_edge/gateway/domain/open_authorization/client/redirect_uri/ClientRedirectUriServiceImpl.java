package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri;


import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientRedirectUriServiceImpl implements ClientRedirectUriService {

    @Override
    @Transactional
    public Mono<ClientRedirectUri> create(Long clientId, ClientRedirectUriRequest dto) {
        return null;
    }

    @Override
    public Mono<ClientRedirectUri> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    public Flux<ClientRedirectUri> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Flux<ClientRedirectUri> findAllByClientIdAndType(Long clientId, RedirectUriType type) {
        return null;
    }

    @Override
    public Mono<ClientRedirectUri> update(Long clientId, Long id, ClientRedirectUriRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientRedirectUriResponse> toDTO(ClientRedirectUri entity) {
        return null;
    }
}
