package com.icb.identity_edge.authserver.domain.open_authorization.client.dto;

import java.time.LocalDateTime;

public record ClientCompactResponse(
        Long id,
        String name,
        String clientId,
        boolean accountNonExpired,
        boolean accountNonLocked,
        boolean credentialsNonExpired,
        boolean enabled,
        LocalDateTime createdDate
) {
}
