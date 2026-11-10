package com.icb.identity_edge.gateway.domain.cors;


import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class CorsConfigServiceImpl implements CorsConfigService {

    @Override
    public Mono<CorsConfig> create(CorsConfigRequest dto) {
        return null;
    }

    @Override
    public Flux<CorsConfig> findAll() {
        return null;
    }

    @Override
    public Mono<CorsConfig> findById(Long id) {
        return null;
    }

    @Override
    public Mono<CorsConfig> findByOrigin(String origin) {
        return null;
    }

    @Override
    public Mono<CorsConfig> update(Long id, CorsConfigRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }

    @Override
    public Mono<CorsConfigResponse> toDTO(CorsConfig corsConfig) {
        return null;
    }
}
