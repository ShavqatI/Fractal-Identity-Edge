package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.ClientAuthenticationMethod;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import org.springframework.stereotype.Service;

@Service
class ClientAuthenticationMethodMapperServiceImpl implements ClientAuthenticationMethodMapperService {

    @Override
    public ClientAuthenticationMethod toEntity(ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public ClientAuthenticationMethod toEntity(ClientAuthenticationMethod entity, ClientAuthenticationMethodRequest dto) {
        return null;
    }

    @Override
    public ClientAuthenticationMethodResponse toDTO(ClientAuthenticationMethod entity) {
        return null;
    }
}
