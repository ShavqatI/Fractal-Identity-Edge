package com.icb.identity_edge.authserver.domain.authorization.jwk;

import com.icb.identity_edge.authserver.domain.authorization.jwk.dto.GeneratedJwkResponse;

public interface JwkService {

    /** Has the authorization server generate a new signing key pair; nothing is stored. */
    GeneratedJwkResponse generate();
}
