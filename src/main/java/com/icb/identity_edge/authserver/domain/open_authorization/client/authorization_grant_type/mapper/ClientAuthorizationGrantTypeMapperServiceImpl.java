package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;

@Service
class ClientAuthorizationGrantTypeMapperServiceImpl implements ClientAuthorizationGrantTypeMapperService {

    @Override
    public ClientAuthorizationGrantTypeResponse toEntity(ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }
}
