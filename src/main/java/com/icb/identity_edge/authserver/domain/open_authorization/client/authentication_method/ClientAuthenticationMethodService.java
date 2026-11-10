package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method;


import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;

import java.util.List;

public interface ClientAuthenticationMethodService {

    ClientAuthenticationMethod toEntity(ClientAuthenticationMethodRequest dto);

    ClientAuthenticationMethod create(Long clientId, ClientAuthenticationMethodRequest dto);
    List<ClientAuthenticationMethod> findAllByClientId(Long clientId);
    ClientAuthenticationMethod findById(Long clientId, Long id);

    ClientAuthenticationMethod update(Long clientId, Long id, ClientAuthenticationMethodRequest dto);

    void delete(Long clientId, Long id);

    ClientAuthenticationMethodResponse toDTO(ClientAuthenticationMethod authenticationMethod);
}
