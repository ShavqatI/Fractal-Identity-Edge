package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri;


import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;

import java.util.List;

public interface ClientRedirectUriService {
    ClientRedirectUri toEntity(ClientRedirectUriRequest dto);

    ClientRedirectUri create(Long clientId, ClientRedirectUriRequest dto);
    ClientRedirectUri findById(Long clientId, Long id);
    List<ClientRedirectUri> findAllByClientId(Long clientId);

    ClientRedirectUri update(Long clientId, Long id, ClientRedirectUriRequest dto);

    void delete(Long clientId, Long id);

    ClientRedirectUriResponse toDTO(ClientRedirectUri entity);
}
