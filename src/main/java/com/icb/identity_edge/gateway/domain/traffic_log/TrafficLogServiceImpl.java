package com.icb.identity_edge.gateway.domain.traffic_log;

import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class TrafficLogServiceImpl implements TrafficLogService {

    @Override
    public Mono<TrafficLog> create(TrafficLogRequest dto) {
        return null;
    }

    @Override
    public Flux<TrafficLog> findAll() {
        return null;
    }

    @Override
    public Mono<TrafficLog> findById(Long id) {
        return null;
    }

    @Override
    public Flux<TrafficLog> findByUri(String uri) {
        return null;
    }
}
