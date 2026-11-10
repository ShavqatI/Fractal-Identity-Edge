package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class AuthorizationGrantTypeServiceImpl implements AuthorizationGrantTypeService {

    @Override
    @Transactional
    public AuthorizationGrantType create(AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthorizationGrantType> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizationGrantType findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizationGrantType findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public AuthorizationGrantType update(Long id, AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public AuthorizationGrantTypeResponse toDTO(AuthorizationGrantType authorizationGrantType) {
        return null;
    }
}
