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
    public List<ClientAuthorizationGrantType> findByClientId(Long clientId) {
        return null;
    }

    @Override
    public ClientAuthorizationGrantType toEntity(ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public ClientAuthorizationGrantType create(Long clientId, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientAuthorizationGrantType> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientAuthorizationGrantType findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientAuthorizationGrantType update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }

    @Override
    public ClientAuthorizationGrantTypeResponse toDTO(ClientAuthorizationGrantType entity) {
        return null;
    }
}
