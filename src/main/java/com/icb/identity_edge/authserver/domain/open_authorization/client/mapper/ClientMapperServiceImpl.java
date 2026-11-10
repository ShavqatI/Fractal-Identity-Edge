package com.icb.identity_edge.authserver.domain.open_authorization.client.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import org.springframework.stereotype.Service;

@Service
class ClientMapperServiceImpl implements ClientMapperService {

    @Override
    public ClientResponse toEntity(ClientRequest dto) {
        return null;
    }
}
