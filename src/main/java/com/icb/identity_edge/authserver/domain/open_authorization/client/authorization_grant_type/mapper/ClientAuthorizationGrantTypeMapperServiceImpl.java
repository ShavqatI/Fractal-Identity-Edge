package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.ClientAuthorizationGrantType;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;

@Service
class ClientAuthorizationGrantTypeMapperServiceImpl implements ClientAuthorizationGrantTypeMapperService {

    @Override
    public ClientAuthorizationGrantType toEntity(ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public ClientAuthorizationGrantType toEntity(ClientAuthorizationGrantType entity, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    public ClientAuthorizationGrantTypeResponse toDTO(ClientAuthorizationGrantType entity) {
        return null;
    }
}
