package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ClientScope;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;

public interface ClientScopeMapperService {

    ClientScope toEntity(ClientScopeRequest dto);
    ClientScope toEntity(ClientScope entity, ClientScopeRequest dto);
    ClientScopeResponse toDTO(ClientScope entity);
    }
