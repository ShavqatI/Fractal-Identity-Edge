package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;

public interface ClientScopeMapperService {

    ClientScopeResponse toEntity(ClientScopeRequest dto);
    }
