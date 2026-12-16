package com.icb.identity_edge.authserver.domain.authorization.user.dto;

public record ChangePasswordRequest(String oldPassword, String newPassword) {
    /** Hides both passwords, so they never end up in a log. */
    @Override
    public String toString() {
        return "ChangePasswordRequest[oldPassword=****, newPassword=****]";
    }
}
