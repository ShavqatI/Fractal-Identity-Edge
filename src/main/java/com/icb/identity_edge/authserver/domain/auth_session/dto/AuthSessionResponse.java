package com.icb.identity_edge.authserver.domain.auth_session.dto;

import com.icb.identity_edge.authserver.domain.auth_session.AuthSessionStatus;
import com.icb.identity_edge.authserver.domain.auth_session.PrincipalType;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

/** One sign-in attempt recorded by the authorization server. */
public record AuthSessionResponse(
        Long id,
        @Nullable PrincipalType principalType,
        @Nullable String principalName,
        @Nullable AuthSessionStatus status,
        @Nullable String failureReason,
        @Nullable String authenticationMethod,
        @Nullable String host,
        @Nullable String userAgent,
        @Nullable String requestUri,
        @Nullable LocalDateTime createdDate
) {
}
