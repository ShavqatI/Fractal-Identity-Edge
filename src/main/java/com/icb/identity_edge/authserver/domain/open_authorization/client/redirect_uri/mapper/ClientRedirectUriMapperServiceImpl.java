package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import org.springframework.stereotype.Service;

@Service
class ClientRedirectUriMapperServiceImpl implements ClientRedirectUriMapperService {

    @Override
    public ClientRedirectUriResponse toEntity(ClientRedirectUriRequest dto) {
        return null;
    }
}
