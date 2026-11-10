package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.ClientRedirectUri;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import org.springframework.stereotype.Service;

@Service
class ClientRedirectUriMapperServiceImpl implements ClientRedirectUriMapperService {

    @Override
    public ClientRedirectUri toEntity(ClientRedirectUriRequest dto) {
        return null;
    }

    @Override
    public ClientRedirectUri toEntity(ClientRedirectUri entity, ClientRedirectUriRequest dto) {
        return null;
    }

    @Override
    public ClientRedirectUriResponse toDTO(ClientRedirectUri entity) {
        return null;
    }
}
