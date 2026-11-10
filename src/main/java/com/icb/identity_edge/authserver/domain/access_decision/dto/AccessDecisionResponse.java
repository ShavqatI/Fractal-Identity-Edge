package com.icb.identity_edge.authserver.domain.access_decision.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AccessDecisionResponse(
        boolean allowed,
        String reason
) {
    public static AccessDecisionResponse allow() {
        return new AccessDecisionResponse(true, null);
    }

    public static AccessDecisionResponse deny(String reason) {
        return new AccessDecisionResponse(false, reason);
    }
}