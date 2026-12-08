package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public record FederatedIdentityRequest(

        @NotBlank
        @Size(max = 100)
        String registrationId,

        @NotBlank
        @Size(max = 255)
        String subject,

        @NotBlank
        @Size(max = 255)
        String principalName,

        @Nullable Map<String, Object> attributes
) { }
