package com.icb.identity_edge.authserver.domain.authorization.permission;


import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionActiveResponse;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionRequest;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class PermissionServiceImpl implements PermissionService {

    @Override
    public List<Permission> getUserPermissions(Authentication authentication) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> getUserPermissions(String username) {
        return null;
    }

    @Override
    @Transactional
    public Permission create(PermissionRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Permission findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> findAllByRoleId(Long roleId) {
        return null;
    }

    @Override
    @Transactional
    public Permission update(Long id, PermissionRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public PermissionResponse toDTO(Permission permission) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> getActivePermissions(Authentication authentication) {
        return null;
    }

    @Override
    public List<PermissionActiveResponse> getUserActivePermissions(Authentication authentication) {
        return null;
    }

    @Override
    public boolean hasAccess(String username, String url, String httpMethod) {
        return false;
    }
}
