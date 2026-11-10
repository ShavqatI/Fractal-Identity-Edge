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
    public AuthorizationGrantTypeResponse create(AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthorizationGrantTypeResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizationGrantTypeResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizationGrantTypeResponse findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public AuthorizationGrantTypeResponse update(Long id, AuthorizationGrantTypeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }
}
