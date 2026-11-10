package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri;


import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientRedirectUriServiceImpl implements ClientRedirectUriService {

    @Override
    @Transactional
    public ClientRedirectUri create(Long clientId, ClientRedirectUriRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientRedirectUri findById(Long clientId, Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientRedirectUri> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    @Transactional
    public ClientRedirectUri update(Long clientId, Long id, ClientRedirectUriRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long clientId, Long id) {
    }

    @Override
    public ClientRedirectUriResponse toDTO(ClientRedirectUri entity) {
        return null;
    }

    @Override
    public ClientRedirectUri toEntity(ClientRedirectUriRequest dto) {
        return null;
    }
}
