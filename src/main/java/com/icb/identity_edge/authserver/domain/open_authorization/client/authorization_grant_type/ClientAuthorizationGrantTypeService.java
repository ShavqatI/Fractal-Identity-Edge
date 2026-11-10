package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type;


import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;

import java.util.List;

public interface ClientAuthorizationGrantTypeService {
    List<ClientAuthorizationGrantType> findByClientId(Long clientId);
    ClientAuthorizationGrantType toEntity(ClientAuthorizationGrantTypeRequest dto);

    ClientAuthorizationGrantType create(Long clientId, ClientAuthorizationGrantTypeRequest dto);
    List<ClientAuthorizationGrantType> findAllByClientId(Long clientId);
    ClientAuthorizationGrantType findById(Long clientId, Long id);

    ClientAuthorizationGrantType update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto);

    void delete(Long clientId, Long id);

    ClientAuthorizationGrantTypeResponse toDTO(ClientAuthorizationGrantType entity);
}
