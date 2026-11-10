package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientAuthorizationGrantTypeServiceImpl implements ClientAuthorizationGrantTypeService {

    @Override
    @Transactional(readOnly = true)
    public List<ClientAuthorizationGrantTypeResponse> findByClientId(Long clientId) {
        return null;
    }

    @Override
    public ClientAuthorizationGrantTypeResponse toEntity(ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public ClientAuthorizationGrantTypeResponse create(Long clientId, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientAuthorizationGrantTypeResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientAuthorizationGrantTypeResponse findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientAuthorizationGrantTypeResponse update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }
}
