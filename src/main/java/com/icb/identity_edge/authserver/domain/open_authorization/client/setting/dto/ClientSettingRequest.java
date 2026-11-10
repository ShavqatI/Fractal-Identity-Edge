package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto;

public record ClientSettingRequest(
         boolean proofKey,
         boolean authorizationConsent,
         String jwkSetUrl
) { }
