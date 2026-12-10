package com.icb.identity_edge.authserver.domain.authorization.jwk.dto;

/**
 * A new RSA key pair from the authorization server, both keys Base64-encoded (private key PKCS#8, public key X.509).
 * The server does not store it.
 */
public record GeneratedJwkResponse(
        String keyId,
        String algorithm,
        int keySize,
        String privateKey,
        String publicKey
) {
    /** Hides the private key, so it never ends up in a log. */
    @Override
    public String toString() {
        return "GeneratedJwkResponse[keyId=" + keyId + ", algorithm=" + algorithm + ", keySize=" + keySize + ", privateKey=****]";
    }
}
