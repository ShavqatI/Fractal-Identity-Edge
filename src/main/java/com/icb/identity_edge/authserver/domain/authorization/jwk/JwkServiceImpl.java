
package com.icb.identity_edge.authserver.domain.authorization.jwk;

import org.springframework.stereotype.Service;

import java.util.List;
import com.icb.identity_edge.authserver.domain.authorization.jwk.dto.JwkResponse;

@Service
class JwkServiceImpl implements JwkService {

    @Override
    public List<JwkResponse> findAll() {
        return null;
    }

    @Override
    public void generateKey() {
    }
}
