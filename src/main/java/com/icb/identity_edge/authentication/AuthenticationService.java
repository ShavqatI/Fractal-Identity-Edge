package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.dto.AuthenticateRequest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;

/**
 * Checks user credentials against the SSO (authorization server).
 */
public interface AuthenticationService {

    /**
     * Sends the credentials to the SSO {@code authenticate} endpoint.
     *
     * @throws BadCredentialsException        if the SSO rejects the username or password
     * @throws AuthenticationServiceException if the SSO cannot be reached or answers with an unexpected error
     */
    void authenticate(AuthenticateRequest request);
}
