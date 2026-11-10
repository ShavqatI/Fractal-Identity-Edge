package com.icb.identity_edge.authserver.domain.open_authorization.client.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.Client;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientCompactResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.stereotype.Service;




@Service
class ClientMapperServiceImpl implements ClientMapperService {

    @Override
    public ClientResponse toDTO(Client client) {
        return null;
    }

    @Override
    public ClientCompactResponse toCompactDTO(Client client) {
        return null;
    }

    @Override
    public Client toEntity(ClientRequest dto) {
        return null;
    }

    @Override
    public Client toEntity(Client client, ClientRequest dto) {
        return null;
    }

    @Override
    public RegisteredClient toRegisteredClient(Client client) {
        return null;
    }
}
