package com.icb.identity_edge.authserver.domain.access_decision;

import org.springframework.security.core.Authentication;

public interface AccessDecisionService {

    boolean hasAccess(Authentication authentication, String url, String httpMethod);
}
