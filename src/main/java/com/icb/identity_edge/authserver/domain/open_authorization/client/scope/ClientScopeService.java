package com.icb.identity_edge.authserver.domain.open_authorization.client.scope;


import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;

import java.util.List;

public interface ClientScopeService {

    List<ClientScope> findAllByClientId(Long clientId);

    ClientScope toEntity(ClientScopeRequest dto);

    ClientScope create(Long clientId, ClientScopeRequest dto);

    ClientScope findById(Long clientId, Long id);

    ClientScope update(Long clientId, Long id, ClientScopeRequest dto);

    void delete(Long clientId, Long id);

    ClientScopeResponse toDTO(ClientScope entity);
}
