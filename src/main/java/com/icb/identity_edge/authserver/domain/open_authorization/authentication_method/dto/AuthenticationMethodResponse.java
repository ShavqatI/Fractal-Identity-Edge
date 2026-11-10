package com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto;

import java.time.LocalDateTime;

public record AuthenticationMethodResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
