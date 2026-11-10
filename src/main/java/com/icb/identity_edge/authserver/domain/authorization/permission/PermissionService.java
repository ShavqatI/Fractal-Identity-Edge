package com.icb.identity_edge.authserver.domain.authorization.permission;


import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionActiveResponse;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionRequest;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface PermissionService {

    List<Permission> getUserPermissions(Authentication authentication);
    List<Permission> getUserPermissions(String username);

    Permission create(PermissionRequest dto);

    Permission findById(Long id);

    List<Permission> findAll();

    List<Permission> findAllByRoleId(Long roleId);

    Permission update(Long id, PermissionRequest dto);

    void delete(Long id);

    PermissionResponse toDTO(Permission permission);

    List<Permission> getActivePermissions(Authentication authentication);
    List<PermissionActiveResponse> getUserActivePermissions(Authentication authentication);
    boolean hasAccess(String username, String url, String httpMethod);

}
