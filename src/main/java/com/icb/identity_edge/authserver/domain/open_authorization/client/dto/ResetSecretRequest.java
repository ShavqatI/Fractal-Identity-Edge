package com.icb.identity_edge.authserver.domain.open_authorization.client.dto;

public record ResetSecretRequest(String secret) {
    /** Hides the secret, so it never ends up in a log. */
    @Override
    public String toString() {
        return "ResetSecretRequest[secret=****]";
    }
}
