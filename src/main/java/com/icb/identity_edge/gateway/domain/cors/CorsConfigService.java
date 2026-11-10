package com.icb.identity_edge.gateway.domain.cors;


import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CorsConfigService {

    Mono<CorsConfig> create(CorsConfigRequest dto);
    Flux<CorsConfig> findAll();
    Mono<CorsConfig> findById(Long id);
    Mono<CorsConfig> findByOrigin(String origin);
    Mono<CorsConfig> update(Long id, CorsConfigRequest dto);
    Mono<Void> delete(Long id);
    Mono<CorsConfigResponse> toDTO(CorsConfig corsConfig);
}
