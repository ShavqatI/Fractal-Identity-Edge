package com.icb.identity_edge.gateway.domain.traffic_log.dto;

import java.time.LocalDateTime;

public record TrafficLogRequest(
         String method,
         String uri,
         String headers,
         String requestBody,
         String responseBody,
         String host,
         String userAgent,
         String username,
         LocalDateTime requestTimestamp,
         LocalDateTime responseTimestamp

)
{}