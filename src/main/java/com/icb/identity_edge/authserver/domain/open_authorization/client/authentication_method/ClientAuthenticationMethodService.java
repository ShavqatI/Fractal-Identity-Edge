package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;

import java.util.List;

public interface ClientAuthenticationMethodService {

    ClientAuthenticationMethodResponse toEntity(ClientAuthenticationMethodRequest dto);

    ClientAuthenticationMethodResponse create(Long clientId, ClientAuthenticationMethodRequest dto);
    List<ClientAuthenticationMethodResponse> findAllByClientId(Long clientId);
    ClientAuthenticationMethodResponse findById(Long clientId, Long id);

    ClientAuthenticationMethodResponse update(Long clientId, Long id, ClientAuthenticationMethodRequest dto);

    void delete(Long clientId, Long id);

}
