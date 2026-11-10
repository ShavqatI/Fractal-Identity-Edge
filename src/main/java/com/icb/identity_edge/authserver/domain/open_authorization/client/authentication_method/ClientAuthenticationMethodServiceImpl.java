package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method;


import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientAuthenticationMethodServiceImpl implements ClientAuthenticationMethodService {

    @Override
    @Transactional
    public ClientAuthenticationMethod create(Long clientId, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientAuthenticationMethod> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientAuthenticationMethod findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ClientAuthenticationMethod update(Long clientId, Long id, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }

    @Override
    public ClientAuthenticationMethodResponse toDTO(ClientAuthenticationMethod authenticationMethod) {
        return null;
    }

    @Override
    public ClientAuthenticationMethod toEntity(ClientAuthenticationMethodRequest dto) {
        return null;
    }
}
