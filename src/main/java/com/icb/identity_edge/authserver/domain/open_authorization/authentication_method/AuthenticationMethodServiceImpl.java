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
    public AuthenticationMethod create(AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthenticationMethod> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticationMethod findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticationMethod findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public AuthenticationMethod update(Long id, AuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public AuthenticationMethodResponse toDTO(AuthenticationMethod authenticationMethod) {
        return null;
    }
}
