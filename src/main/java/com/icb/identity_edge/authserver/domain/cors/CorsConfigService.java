package com.icb.identity_edge.authserver.domain.cors;


import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;

import java.util.List;

public interface CorsConfigService {

    CorsConfig create(CorsConfigRequest dto);
    List<CorsConfig> findAll();
    CorsConfig findById(Long id);
    CorsConfig findByOrigin(String origin);
    CorsConfig update(Long id, CorsConfigRequest dto);
    void delete(Long id);
    CorsConfigResponse toDTO(CorsConfig corsConfig);
    void save(CorsConfig corsConfig);
}
