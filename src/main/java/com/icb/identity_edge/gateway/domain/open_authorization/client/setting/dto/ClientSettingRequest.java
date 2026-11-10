package com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto;

public record ClientSettingRequest(
         boolean proofKey,
         boolean authorizationConsent,
         String jwkSetUrl
) { }
