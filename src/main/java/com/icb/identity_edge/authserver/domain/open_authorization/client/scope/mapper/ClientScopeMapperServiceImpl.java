package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ClientScope;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.stereotype.Service;

@Service
class ClientScopeMapperServiceImpl implements ClientScopeMapperService {

    @Override
    public ClientScope toEntity(ClientScopeRequest dto) {
        return null;
    }

    @Override
    public ClientScope toEntity(ClientScope entity, ClientScopeRequest dto) {
        return null;
    }

    @Override
    public ClientScopeResponse toDTO(ClientScope entity) {
        return null;
    }
}
