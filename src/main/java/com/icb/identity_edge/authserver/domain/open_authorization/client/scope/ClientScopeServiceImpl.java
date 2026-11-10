package com.icb.identity_edge.authserver.domain.open_authorization.client.scope;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientScopeServiceImpl implements ClientScopeService {

    @Override
    public ClientScopeResponse toEntity(ClientScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public ClientScopeResponse create(Long clientId, ClientScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientScopeResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientScopeResponse findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientScopeResponse update(Long clientId, Long id, ClientScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }
}
