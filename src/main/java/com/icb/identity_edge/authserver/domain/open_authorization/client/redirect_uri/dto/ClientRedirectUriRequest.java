package com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.dto;

public record ClientRedirectUriRequest(
         String uri,
         String description
) { }
