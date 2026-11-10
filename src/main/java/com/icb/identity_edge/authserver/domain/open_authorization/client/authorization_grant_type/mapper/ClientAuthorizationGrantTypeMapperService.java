package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;

public interface ClientAuthorizationGrantTypeMapperService {

    ClientAuthorizationGrantTypeResponse toEntity(ClientAuthorizationGrantTypeRequest dto);
    }
