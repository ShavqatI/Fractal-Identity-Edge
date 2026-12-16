package com.icb.identity_edge.authserver.domain.authorization.user.dto;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UserRequest(

        @NotBlank
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9._-]*$", message = "Username must start with a letter and contain only English letters, digits, dots, underscores, and hyphens")
        String username,

        @NotBlank
        @Size(min = 3, max = 50, message = "Password must be between 8 and 50 characters")
        String password,

        boolean passwordChangeRequired,

        List<UserRoleRequest> roles
) {
    /** Hides the password, so it never ends up in a log. */
    @Override
    public String toString() {
        return "UserRequest[username=" + username + ", password=****, passwordChangeRequired=" + passwordChangeRequired + ", roles=" + roles + "]";
    }
}
