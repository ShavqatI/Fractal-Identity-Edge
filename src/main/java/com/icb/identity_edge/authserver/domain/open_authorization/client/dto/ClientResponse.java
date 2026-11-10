package com.icb.identity_edge.authserver.domain.open_authorization.client.dto;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;

import java.time.LocalDateTime;
import java.util.List;

public record ClientResponse(
        Long id,
        String name,
        String clientId,
        boolean accountNonExpired,
        boolean accountNonLocked,
        boolean credentialsNonExpired,
        boolean enabled,
        List<ClientAuthenticationMethodResponse> authenticationMethods,
        List<ClientAuthorizationGrantTypeResponse> authorizationGrantTypes,
        List<ClientRedirectUriResponse> redirectUris,
        List<ClientScopeResponse> scopes,
        List<ClientSettingResponse> settings,
        List<ClientTokenSettingResponse> tokenSettings,
        LocalDateTime createdDate
) {
}
