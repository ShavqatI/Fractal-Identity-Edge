package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.dto.AuthenticateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * Spring Security provider for the login form: the username and password are checked by the SSO through
 * {@link AuthenticationService}. On success the user is logged in to identity-edge and their {@link AccessToken} is
 * kept as the authentication details, in the HTTP session; the password is not kept.
 */
@Component
class SsoAuthenticationProvider implements AuthenticationProvider {

    private static final Logger log = LoggerFactory.getLogger(SsoAuthenticationProvider.class);

    private final AuthenticationService authenticationService;

    SsoAuthenticationProvider(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        String password = String.valueOf(Objects.requireNonNullElse(authentication.getCredentials(), ""));

        String token;
        try {
            token = authenticationService.authenticate(new AuthenticateRequest(username, password));
        } catch (AuthenticationServiceException e) {
            // The login page only shows a general error, so the reason has to be in the log.
            log.warn("Login of user {} failed: {}", username, e.getMessage());
            throw e;
        }

        var authenticated = UsernamePasswordAuthenticationToken.authenticated(username, null, List.of());
        // Not the credentials: Spring Security erases those after the login.
        authenticated.setDetails(new AccessToken(token));
        return authenticated;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    /** The user's access token for the authorization server and the gateway. */
    record AccessToken(String value) implements Serializable {

        @Override
        public String toString() {
            // Never log the token.
            return "AccessToken[hidden]";
        }
    }
}
