package com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto;

import java.time.LocalDateTime;

public record TokenFormatResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdDate
) {
}
