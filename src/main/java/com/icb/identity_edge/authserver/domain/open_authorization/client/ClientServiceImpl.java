package com.icb.identity_edge.authserver.domain.open_authorization.client;


import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.*;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ClientServiceImpl implements ClientService {

    @Override
    @Transactional
    public Client create(ClientRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public Client update(Long id,ClientRequest dto) {
        return null;
    }

    @Override
    public List<Client> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Client findByClientId(String clientId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Client findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public RegisteredClient toRegisteredClient(Client client) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public Client save(Client client) {
        return null;
    }

    @Override
    public void resetSecret(Long id, ResetSecretRequest dto) {
    }

    @Override
    public void changeSecret(Long id, ChangeSecretRequest dto) {
    }

    @Override
    public ClientResponse toDTO(Client client) {
        return null;
    }

    @Override
    public ClientCompactResponse toCompactDTO(Client client) {
        return null;
    }
}
