package com.icb.identity_edge.gateway.security.permission.dto;


import org.springframework.http.HttpMethod;

import java.net.URI;

public record PermissionCheckRequest(
        String url,
        String method
) {
    public static PermissionCheckRequest of(URI downstreamUrl, HttpMethod method) {
        return new PermissionCheckRequest(downstreamUrl.toString(), method.name());
    }
}