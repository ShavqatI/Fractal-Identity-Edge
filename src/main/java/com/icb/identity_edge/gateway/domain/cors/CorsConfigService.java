package com.icb.identity_edge.gateway.domain.cors;

import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CorsConfigService {

    Mono<CorsConfigResponse> create(CorsConfigRequest dto);
    Flux<CorsConfigResponse> findAll();
    Mono<CorsConfigResponse> findById(Long id);
    Mono<CorsConfigResponse> findByOrigin(String origin);
    Mono<CorsConfigResponse> update(Long id, CorsConfigRequest dto);
    Mono<Void> delete(Long id);
}
