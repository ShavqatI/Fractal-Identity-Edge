package com.icb.identity_edge.authserver.domain.open_authorization.client;

import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientServiceImpl implements ClientService {

    @Override
    @Transactional
    public ClientResponse create(ClientRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public ClientResponse update(Long id,ClientRequest dto) {
        return null;
    }

    @Override
    public List<ClientResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse findByClientId(String clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public void resetSecret(Long id, ResetSecretRequest dto) {
    }

    @Override
    public void changeSecret(Long id, ChangeSecretRequest dto) {
    }
}
