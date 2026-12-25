package com.icb.identity_edge.gateway.domain.traffic_log.dto;

import java.util.List;

/**
 * One page of a paged gateway list, as the gateway's {@code PageResponse} returns it. {@code page} is zero-based.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
