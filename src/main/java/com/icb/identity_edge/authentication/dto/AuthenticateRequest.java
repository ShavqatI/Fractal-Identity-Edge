package com.icb.identity_edge.authentication.dto;

/**
 * Body of {@code POST /authenticate} on the authorization server.
 */
public record AuthenticateRequest(String username, String password) {

    @Override
    public String toString() {
        // Never log the password.
        return "AuthenticateRequest[username=" + username + "]";
    }
}
