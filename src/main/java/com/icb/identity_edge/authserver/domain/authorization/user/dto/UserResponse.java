package com.icb.identity_edge.authserver.domain.authorization.user.dto;

import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String username,
        boolean accountNonExpired,
        boolean accountNonLocked,
        boolean credentialsNonExpired,
        boolean enabled,
        List<UserRoleResponse> roles,
        @Nullable List<FederatedIdentityResponse> federatedIdentities,
        LocalDateTime createdDate,
        @Nullable LocalDateTime updatedDate

) {
}
