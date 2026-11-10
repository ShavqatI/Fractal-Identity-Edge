package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;

import java.util.List;

public interface ClientAuthorizationGrantTypeService {
    List<ClientAuthorizationGrantTypeResponse> findByClientId(Long clientId);
    ClientAuthorizationGrantTypeResponse toEntity(ClientAuthorizationGrantTypeRequest dto);

    ClientAuthorizationGrantTypeResponse create(Long clientId, ClientAuthorizationGrantTypeRequest dto);
    List<ClientAuthorizationGrantTypeResponse> findAllByClientId(Long clientId);
    ClientAuthorizationGrantTypeResponse findById(Long clientId, Long id);

    ClientAuthorizationGrantTypeResponse update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto);

    void delete(Long clientId, Long id);

}
