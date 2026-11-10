package com.icb.identity_edge.authserver.domain.open_authorization.client;


import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.*;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import java.util.List;

public interface ClientService {

    Client create(ClientRequest dto);
    Client update(Long id,ClientRequest dto);
    List<Client> findAll();
    Client findByClientId(String clientId);
    Client findById(Long id);
    RegisteredClient toRegisteredClient(Client client);
    void delete(Long id);

    Client save(Client client);
    void resetSecret(Long id, ResetSecretRequest dto);
    void changeSecret(Long id, ChangeSecretRequest dto);

    ClientResponse toDTO(Client client);
    ClientCompactResponse toCompactDTO(Client client);


}
