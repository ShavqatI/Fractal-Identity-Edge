package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;

import java.time.LocalDateTime;

public record ClientAuthenticationMethodResponse(
        Long id,
        AuthenticationMethodResponse authenticationMethod,
        LocalDateTime createdDate

) {
}
