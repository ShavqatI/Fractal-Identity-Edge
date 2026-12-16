package com.icb.identity_edge.authserver.domain.open_authorization.client.dto;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;

import java.util.List;

public record ClientRequest(
        String name,
        String clientId,
        String clientSecret,
        boolean accountNonExpired,
        boolean accountNonLocked,
        boolean credentialsNonExpired,
        boolean enabled,
        List<ClientAuthenticationMethodRequest> authenticationMethods,
        List<ClientAuthorizationGrantTypeRequest> authorizationGrantTypes,
        List<ClientRedirectUriRequest> redirectUris,
        List<ClientScopeRequest> scopes,
        List<ClientSettingRequest> settings,
        List<ClientTokenSettingRequest> tokenSettings
) {
    /** Hides the client secret, so it never ends up in a log. */
    @Override
    public String toString() {
        return "ClientRequest[name=" + name + ", clientId=" + clientId + ", clientSecret=****, enabled=" + enabled + "]";
    }
}
