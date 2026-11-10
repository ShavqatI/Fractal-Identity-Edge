package com.icb.identity_edge.gateway.domain.cors;

import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayCorsConfigServiceImpl implements CorsConfigService {

    @Override
    public Mono<CorsConfigResponse> create(CorsConfigRequest dto) {
        return null;
    }

    @Override
    public Flux<CorsConfigResponse> findAll() {
        return null;
    }

    @Override
    public Mono<CorsConfigResponse> findById(Long id) {
        return null;
    }

    @Override
    public Mono<CorsConfigResponse> findByOrigin(String origin) {
        return null;
    }

    @Override
    public Mono<CorsConfigResponse> update(Long id, CorsConfigRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long id) {
        return null;
    }
}
