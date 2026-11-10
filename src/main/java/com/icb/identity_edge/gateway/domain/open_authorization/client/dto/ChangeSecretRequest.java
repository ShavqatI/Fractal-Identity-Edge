package com.icb.identity_edge.gateway.domain.open_authorization.client.dto;

public record ChangeSecretRequest(String oldSecret, String newSecret) {}
