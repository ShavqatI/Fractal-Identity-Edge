package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.ClientAuthenticationMethod;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;

public interface ClientAuthenticationMethodMapperService {

    ClientAuthenticationMethod toEntity(ClientAuthenticationMethodRequest dto);
    ClientAuthenticationMethod toEntity(ClientAuthenticationMethod entity,ClientAuthenticationMethodRequest dto);
    ClientAuthenticationMethodResponse toDTO(ClientAuthenticationMethod entity);
    }
