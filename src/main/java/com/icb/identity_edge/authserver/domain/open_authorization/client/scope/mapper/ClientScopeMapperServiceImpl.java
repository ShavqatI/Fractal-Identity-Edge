package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.stereotype.Service;

@Service
class ClientScopeMapperServiceImpl implements ClientScopeMapperService {

    @Override
    public ClientScopeResponse toEntity(ClientScopeRequest dto) {
        return null;
    }
}
