package com.icb.identity_edge.gateway.domain.traffic_log;

import com.icb.identity_edge.gateway.domain.traffic_log.dto.PageResponse;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import reactor.core.publisher.Mono;

/** The gateway's traffic log, read page by page, newest entry first. {@code page} is zero-based. */
public interface TrafficLogService {

    Mono<PageResponse<TrafficLogResponse>> findAll(int page, int size);

    Mono<TrafficLogResponse> findById(Long id);

    Mono<PageResponse<TrafficLogResponse>> findByUri(String uri, int page, int size);
}
