package com.icb.identity_edge.authserver.domain.authorization.permission;

import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionActiveResponse;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionRequest;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface PermissionService {

    List<PermissionResponse> getUserPermissions(Authentication authentication);
    List<PermissionResponse> getUserPermissions(String username);

    PermissionResponse create(PermissionRequest dto);

    PermissionResponse findById(Long id);

    List<PermissionResponse> findAll();

    List<PermissionResponse> findAllByRoleId(Long roleId);

    PermissionResponse update(Long id, PermissionRequest dto);

    void delete(Long id);

    List<PermissionResponse> getActivePermissions(Authentication authentication);
    List<PermissionActiveResponse> getUserActivePermissions(Authentication authentication);
    boolean hasAccess(String username, String url, String httpMethod);

}
