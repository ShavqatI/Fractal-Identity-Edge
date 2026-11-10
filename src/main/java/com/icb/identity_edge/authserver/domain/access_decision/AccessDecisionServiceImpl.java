package com.icb.identity_edge.authserver.domain.access_decision;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;


@Service
class AccessDecisionServiceImpl implements AccessDecisionService {

    @Override
    public boolean hasAccess(Authentication authentication, String url, String httpMethod) {
        return false;
    }
}
