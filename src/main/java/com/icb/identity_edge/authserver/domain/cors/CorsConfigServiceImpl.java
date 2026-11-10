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
    public CorsConfig create(CorsConfigRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorsConfig> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CorsConfig findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CorsConfig findByOrigin(String origin) {
        return null;
    }

    @Override
    @Transactional
    public CorsConfig update(Long id, CorsConfigRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public CorsConfigResponse toDTO(CorsConfig corsConfig) {
        return null;
    }

    @Override
    public void save(CorsConfig corsConfig) {
    }
}
