package com.icb.identity_edge.gateway.domain.traffic_log;


import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TrafficLogService {

    Mono<TrafficLog> create(TrafficLogRequest dto);
    Flux<TrafficLog> findAll();

    Mono<TrafficLog> findById(Long id);

    Flux<TrafficLog> findByUri(String uri);
}
