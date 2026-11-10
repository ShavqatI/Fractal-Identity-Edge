package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;

import java.util.List;

public interface AuthorizationGrantTypeService {

    AuthorizationGrantTypeResponse create(AuthorizationGrantTypeRequest dto);
    List<AuthorizationGrantTypeResponse> findAll();
    AuthorizationGrantTypeResponse findById(Long id);
    AuthorizationGrantTypeResponse findByName(String name);
    AuthorizationGrantTypeResponse update(Long id, AuthorizationGrantTypeRequest dto);
    void delete(Long id);
}
