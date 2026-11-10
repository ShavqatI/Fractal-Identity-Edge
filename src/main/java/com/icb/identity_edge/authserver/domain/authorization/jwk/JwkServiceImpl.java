
package com.icb.identity_edge.authserver.domain.authorization.jwk;


import org.springframework.stereotype.Service;

import java.util.List;

@Service
class JwkServiceImpl implements JwkService {

    @Override
    public List<Jwk> findAll() {
        return null;
    }

    @Override
    public void save(Jwk jwk) {
    }

    @Override
    public void generateKey() {
    }
}
