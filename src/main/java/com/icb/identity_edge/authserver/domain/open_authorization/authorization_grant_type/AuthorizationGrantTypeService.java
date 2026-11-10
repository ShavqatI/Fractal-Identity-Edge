package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type;


import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;

import java.util.List;

public interface AuthorizationGrantTypeService {

    AuthorizationGrantType create(AuthorizationGrantTypeRequest dto);
    List<AuthorizationGrantType> findAll();
    AuthorizationGrantType findById(Long id);
    AuthorizationGrantType findByName(String name);
    AuthorizationGrantType update(Long id, AuthorizationGrantTypeRequest dto);
    void delete(Long id);
    AuthorizationGrantTypeResponse toDTO(AuthorizationGrantType authorizationGrantType);
}
