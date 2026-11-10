package com.icb.identity_edge.authserver.domain.open_authorization.client.scope;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;

import java.util.List;

public interface ClientScopeService {

    List<ClientScopeResponse> findAllByClientId(Long clientId);

    ClientScopeResponse toEntity(ClientScopeRequest dto);

    ClientScopeResponse create(Long clientId, ClientScopeRequest dto);

    ClientScopeResponse findById(Long clientId, Long id);

    ClientScopeResponse update(Long clientId, Long id, ClientScopeRequest dto);

    void delete(Long clientId, Long id);

}
