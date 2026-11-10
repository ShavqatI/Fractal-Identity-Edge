package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.ClientAuthorizationGrantType;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;

public interface ClientAuthorizationGrantTypeMapperService {

    ClientAuthorizationGrantType toEntity(ClientAuthorizationGrantTypeRequest dto);
    ClientAuthorizationGrantType toEntity(ClientAuthorizationGrantType entity, ClientAuthorizationGrantTypeRequest dto);
    ClientAuthorizationGrantTypeResponse toDTO(ClientAuthorizationGrantType entity);
    }
