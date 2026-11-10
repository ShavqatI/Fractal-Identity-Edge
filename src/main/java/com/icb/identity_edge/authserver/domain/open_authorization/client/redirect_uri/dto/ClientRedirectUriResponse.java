package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto;

import java.time.LocalDateTime;

public record ClientRedirectUriResponse(
        Long id,
        String uri,
        String description,
        LocalDateTime createdDate
) {
}
