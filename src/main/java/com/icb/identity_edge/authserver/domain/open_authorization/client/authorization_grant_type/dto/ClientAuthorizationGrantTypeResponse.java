package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto;

import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;

import java.time.LocalDateTime;

public record ClientAuthorizationGrantTypeResponse(
        Long id,
        AuthorizationGrantTypeResponse authorizationGrantType,
        LocalDateTime createdDate
) {
}
