package com.icb.identity_edge.authserver.domain.open_authorization.client.dto;

public record ChangeSecretRequest(String oldSecret, String newSecret) {
    /** Hides both secrets, so they never end up in a log. */
    @Override
    public String toString() {
        return "ChangeSecretRequest[oldSecret=****, newSecret=****]";
    }
}
