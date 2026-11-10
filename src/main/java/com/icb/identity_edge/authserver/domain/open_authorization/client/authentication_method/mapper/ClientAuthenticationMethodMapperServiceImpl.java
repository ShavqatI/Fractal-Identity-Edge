package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import org.springframework.stereotype.Service;

@Service
class ClientAuthenticationMethodMapperServiceImpl implements ClientAuthenticationMethodMapperService {

    @Override
    public ClientAuthenticationMethodResponse toEntity(ClientAuthenticationMethodRequest dto) {
        return null;
    }
}
