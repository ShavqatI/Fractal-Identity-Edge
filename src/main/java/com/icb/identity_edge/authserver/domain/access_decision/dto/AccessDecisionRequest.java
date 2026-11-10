package com.icb.identity_edge.authserver.domain.access_decision.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccessDecisionRequest(
        @NotBlank @Size(max = 2048) String url,
        @NotBlank @Size(max = 10)   String method
) {}