package com.icb.identity_edge.authserver.domain.open_authorization.authentication_method;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;

import java.util.List;

public interface AuthenticationMethodService {

    AuthenticationMethod create(AuthenticationMethodRequest dto);
    List<AuthenticationMethod> findAll();
    AuthenticationMethod findById(Long id);
    AuthenticationMethod findByName(String name);
    AuthenticationMethod update(Long id, AuthenticationMethodRequest dto);
    void delete(Long id);
    AuthenticationMethodResponse toDTO(AuthenticationMethod authenticationMethod);

}
