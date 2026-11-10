package com.icb.identity_edge.authserver.domain.open_authorization.authentication_method;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;

import java.util.List;

public interface AuthenticationMethodService {

    AuthenticationMethodResponse create(AuthenticationMethodRequest dto);
    List<AuthenticationMethodResponse> findAll();
    AuthenticationMethodResponse findById(Long id);
    AuthenticationMethodResponse findByName(String name);
    AuthenticationMethodResponse update(Long id, AuthenticationMethodRequest dto);
    void delete(Long id);

}
