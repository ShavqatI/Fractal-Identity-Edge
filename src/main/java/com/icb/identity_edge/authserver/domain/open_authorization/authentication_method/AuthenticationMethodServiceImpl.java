package com.icb.identity_edge.authserver.domain.open_authorization.authentication_method;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class AuthenticationMethodServiceImpl implements AuthenticationMethodService {

    @Override
    @Transactional
    public AuthenticationMethodResponse create(AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthenticationMethodResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticationMethodResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticationMethodResponse findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public AuthenticationMethodResponse update(Long id, AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }
}
