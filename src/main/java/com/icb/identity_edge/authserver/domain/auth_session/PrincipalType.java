package com.icb.identity_edge.authserver.domain.auth_session;

/** Whether a sign-in attempt was made by a user or by an OAuth client. */
public enum PrincipalType {
    USER,
    CLIENT
}
