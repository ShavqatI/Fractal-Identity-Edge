package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.dto.AuthenticateRequest;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * Spring Security provider for the login form: the username and password are checked by the SSO through
 * {@link AuthenticationService}. On success the user is logged in to identity-edge; the password is not kept.
 */
@Component
class SsoAuthenticationProvider implements AuthenticationProvider {

    private final AuthenticationService authenticationService;

    SsoAuthenticationProvider(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        String password = String.valueOf(Objects.requireNonNullElse(authentication.getCredentials(), ""));

        authenticationService.authenticate(new AuthenticateRequest(username, password));

        return UsernamePasswordAuthenticationToken.authenticated(username, null, List.of());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
