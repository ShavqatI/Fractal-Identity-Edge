package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;

public interface ClientRedirectUriMapperService {

    ClientRedirectUriResponse toEntity(ClientRedirectUriRequest dto);
    }
