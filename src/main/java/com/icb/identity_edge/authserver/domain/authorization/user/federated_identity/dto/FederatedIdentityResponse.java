package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.Map;

public record FederatedIdentityResponse(
        Long id,
        String registrationId,
        String subject,
        String principalName,
        @Nullable Map<String, Object> attributes,
        @Nullable LocalDateTime lastSyncedAt,
        LocalDateTime createdDate,
        @Nullable LocalDateTime updatedDate
) { }
