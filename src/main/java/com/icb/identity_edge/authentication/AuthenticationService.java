package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.dto.AuthenticateRequest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;

/**
 * Checks user credentials against the SSO (authorization server) and gets an access token for the user.
 */
public interface AuthenticationService {

    /**
     * Logs the user in to the SSO and gets an access token for them with the identity-edge OAuth client.
     *
     * @return the access token to send to the authorization server and the gateway
     * @throws BadCredentialsException        if the SSO rejects the username or password
     * @throws AuthenticationServiceException if the SSO cannot be reached or does not issue a token
     */
    String authenticate(AuthenticateRequest request);
}
