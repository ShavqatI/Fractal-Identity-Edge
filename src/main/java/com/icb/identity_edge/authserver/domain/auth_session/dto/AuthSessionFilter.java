package com.icb.identity_edge.authserver.domain.auth_session.dto;

import com.icb.identity_edge.authserver.domain.auth_session.AuthSessionStatus;
import com.icb.identity_edge.authserver.domain.auth_session.PrincipalType;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

/**
 * Filters of the sign-in history; {@code null} (or a blank text) means "any". The server matches principal name and
 * host exactly, and {@code from}/{@code to} against the time of the attempt.
 */
public record AuthSessionFilter(
        @Nullable PrincipalType principalType,
        @Nullable String principalName,
        @Nullable AuthSessionStatus status,
        @Nullable String host,
        @Nullable LocalDateTime from,
        @Nullable LocalDateTime to
) {
    /** No filters: every attempt. */
    public static final AuthSessionFilter NONE = new AuthSessionFilter(null, null, null, null, null, null);
}
