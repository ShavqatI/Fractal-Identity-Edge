package com.icb.identity_edge.authserver.domain.auth_session.dto;

import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * One page of a paged authorization-server list, as Spring Data's {@code PagedModel} returns it:
 * {@code {"content": [...], "page": {"size", "number", "totalElements", "totalPages"}}}. {@code page.number} is
 * zero-based.
 */
public record PagedResponse<T>(
        @Nullable List<T> content,
        @Nullable PageMetadata page
) {
    public record PageMetadata(int size, int number, long totalElements, int totalPages) {
    }

    /** The items, or an empty list when the server sent none. */
    public List<T> items() {
        return content == null ? List.of() : content;
    }

    public int totalPages() {
        return page == null ? 0 : page.totalPages();
    }

    public long totalElements() {
        return page == null ? 0 : page.totalElements();
    }
}
