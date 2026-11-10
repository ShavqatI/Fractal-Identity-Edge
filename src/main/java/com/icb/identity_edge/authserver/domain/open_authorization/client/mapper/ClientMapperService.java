package com.icb.identity_edge.authserver.domain.open_authorization.client.mapper;

import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;

public interface ClientMapperService {

    ClientResponse toEntity(ClientRequest dto);
}