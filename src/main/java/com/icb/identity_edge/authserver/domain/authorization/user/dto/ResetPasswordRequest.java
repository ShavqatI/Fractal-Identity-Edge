package com.icb.identity_edge.authserver.domain.authorization.user.dto;

public record ResetPasswordRequest(String password) {
    /** Hides the password, so it never ends up in a log. */
    @Override
    public String toString() {
        return "ResetPasswordRequest[password=****]";
    }
}
