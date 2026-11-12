package com.icb.identity_edge.authentication.dto;

/**
 * Error body the authorization server returns with {@code 401 Unauthorized}, e.g. {@code {"message":"Invalid credentials"}}.
 */
public record ErrorResponse(String message) {
}
