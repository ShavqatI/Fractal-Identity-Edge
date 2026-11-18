package com.icb.identity_edge.gateway.domain.traffic_log;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;

public interface TrafficLogService {

    Flux<TrafficLogResponse> findAll();

    Mono<TrafficLogResponse> findById(Long id);

    Flux<TrafficLogResponse> findByUri(String uri);
}
