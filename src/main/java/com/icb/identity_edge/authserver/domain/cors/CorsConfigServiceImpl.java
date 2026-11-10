package com.icb.identity_edge.authserver.domain.cors;

import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class CorsConfigServiceImpl implements CorsConfigService {

    @Override
    @Transactional
    public CorsConfigResponse create(CorsConfigRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorsConfigResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CorsConfigResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CorsConfigResponse findByOrigin(String origin) {
        return null;
    }

    @Override
    @Transactional
    public CorsConfigResponse update(Long id, CorsConfigRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }
}
