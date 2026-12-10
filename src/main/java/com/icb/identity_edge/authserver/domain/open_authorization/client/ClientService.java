package com.icb.identity_edge.authserver.domain.open_authorization.client;

import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.*;

import java.util.List;

public interface ClientService {

    ClientResponse create(ClientRequest dto);
    ClientResponse update(Long id,ClientRequest dto);
    List<ClientResponse> findAll();
    ClientResponse findByClientId(String clientId);
    ClientResponse findById(Long id);
    void delete(Long id);

    void resetSecret(Long id, ResetSecretRequest dto);
    void changeSecret(Long id, ChangeSecretRequest dto);
    void lock(Long id);
    void unlock(Long id);

}
