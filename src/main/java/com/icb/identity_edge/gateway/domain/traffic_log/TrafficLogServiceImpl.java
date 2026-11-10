package com.icb.identity_edge.gateway.domain.traffic_log;

import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;

@Service
class TrafficLogServiceImpl implements TrafficLogService {

    @Override
    public Mono<TrafficLogResponse> create(TrafficLogRequest dto) {
        return null;
    }

    @Override
    public Flux<TrafficLogResponse> findAll() {
        return null;
    }

    @Override
    public Mono<TrafficLogResponse> findById(Long id) {
        return null;
    }

    @Override
    public Flux<TrafficLogResponse> findByUri(String uri) {
        return null;
    }
}
