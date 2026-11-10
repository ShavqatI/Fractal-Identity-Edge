package com.icb.identity_edge.authserver.domain.open_authorization.client.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.Client;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientCompactResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

public interface ClientMapperService {

    ClientResponse toDTO(Client client);
    ClientCompactResponse toCompactDTO(Client client);
    RegisteredClient toRegisteredClient(Client client);

    Client toEntity(ClientRequest dto);
    Client toEntity(Client client, ClientRequest dto);
}