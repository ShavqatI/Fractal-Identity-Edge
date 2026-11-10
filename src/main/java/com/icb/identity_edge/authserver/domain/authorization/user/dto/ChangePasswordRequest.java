package com.icb.identity_edge.authserver.domain.authorization.user.dto;

public record ChangePasswordRequest(String oldPassword, String newPassword) {}
