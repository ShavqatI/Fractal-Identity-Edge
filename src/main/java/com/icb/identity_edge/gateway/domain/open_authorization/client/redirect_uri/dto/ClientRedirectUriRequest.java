package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto;

import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.RedirectUriType;

/**
 * @param type CALLBACK, POST_LOGIN or POST_LOGOUT; required by the gateway
 */
public record ClientRedirectUriRequest(
         String uri,
         String description,
         RedirectUriType type
) { }
