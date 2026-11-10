package com.icb.identity_edge.authserver.domain.resource.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResourceRequest(
        @NotBlank
        String name,
        @NotBlank
        String url,
        @NotBlank
        @Pattern(
                regexp = "^(GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS|TRACE|CONNECT)$",
                message = "HTTP method must be a valid HTTP method"
        )
        String httpMethod
) {
}
