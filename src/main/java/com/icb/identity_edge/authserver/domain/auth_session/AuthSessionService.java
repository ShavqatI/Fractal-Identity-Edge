package com.icb.identity_edge.authserver.domain.auth_session;

import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionFilter;
import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionResponse;
import com.icb.identity_edge.authserver.domain.auth_session.dto.PagedResponse;

public interface AuthSessionService {

    /** One page (zero-based) of the sign-in attempts matching {@code filter}, newest first. */
    PagedResponse<AuthSessionResponse> findAll(AuthSessionFilter filter, int page, int size);

    AuthSessionResponse findById(Long id);
}
