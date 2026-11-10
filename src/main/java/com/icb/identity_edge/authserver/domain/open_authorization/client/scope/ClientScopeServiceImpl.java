package com.icb.identity_edge.authserver.domain.open_authorization.client.scope;


import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientScopeServiceImpl implements ClientScopeService {

    @Override
    public ClientScope toEntity(ClientScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public ClientScope create(Long clientId, ClientScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientScope> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientScope findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientScope update(Long clientId, Long id, ClientScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }

    @Override
    public ClientScopeResponse toDTO(ClientScope entity) {
        return null;
    }
}
