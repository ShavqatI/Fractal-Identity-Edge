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
    public List<PermissionResponse> getUserPermissions(Authentication authentication) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getUserPermissions(String username) {
        return null;
    }

    @Override
    @Transactional
    public PermissionResponse create(PermissionRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> findAllByRoleId(Long roleId) {
        return null;
    }

    @Override
    @Transactional
    public PermissionResponse update(Long id, PermissionRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getActivePermissions(Authentication authentication) {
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
