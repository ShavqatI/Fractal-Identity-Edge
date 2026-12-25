package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto;

import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.RedirectUriType;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

public record ClientRedirectUriResponse(
        Long id,
        String uri,
        String description,
        @Nullable RedirectUriType type,
        LocalDateTime createdDate
) {
}
