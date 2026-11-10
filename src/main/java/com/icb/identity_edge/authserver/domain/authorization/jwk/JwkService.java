package com.icb.identity_edge.authserver.domain.authorization.jwk;

import java.util.List;

public interface JwkService {

    List<Jwk> findAll();

    void save(Jwk jwk);

    void generateKey();
}
