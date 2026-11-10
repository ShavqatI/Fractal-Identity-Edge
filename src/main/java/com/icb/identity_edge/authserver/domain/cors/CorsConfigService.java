package com.icb.identity_edge.authserver.domain.cors;

import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;

import java.util.List;

public interface CorsConfigService {

    CorsConfigResponse create(CorsConfigRequest dto);
    List<CorsConfigResponse> findAll();
    CorsConfigResponse findById(Long id);
    CorsConfigResponse findByOrigin(String origin);
    CorsConfigResponse update(Long id, CorsConfigRequest dto);
    void delete(Long id);
}
