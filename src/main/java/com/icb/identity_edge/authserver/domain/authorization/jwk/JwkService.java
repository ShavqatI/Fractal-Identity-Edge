package com.icb.identity_edge.authserver.domain.authorization.jwk;

import java.util.List;
import com.icb.identity_edge.authserver.domain.authorization.jwk.dto.JwkResponse;

public interface JwkService {

    List<JwkResponse> findAll();

    void generateKey();
}
