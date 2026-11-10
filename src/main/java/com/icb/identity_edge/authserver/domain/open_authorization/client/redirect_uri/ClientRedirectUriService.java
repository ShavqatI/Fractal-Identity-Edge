package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri;

import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;

import java.util.List;

public interface ClientRedirectUriService {
    ClientRedirectUriResponse toEntity(ClientRedirectUriRequest dto);

    ClientRedirectUriResponse create(Long clientId, ClientRedirectUriRequest dto);
    ClientRedirectUriResponse findById(Long clientId, Long id);
    List<ClientRedirectUriResponse> findAllByClientId(Long clientId);

    ClientRedirectUriResponse update(Long clientId, Long id, ClientRedirectUriRequest dto);

    void delete(Long clientId, Long id);

}
