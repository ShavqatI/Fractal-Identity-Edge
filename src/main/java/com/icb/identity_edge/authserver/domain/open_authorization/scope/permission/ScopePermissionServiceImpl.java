package com.icb.identity_edge.authserver.domain.open_authorization.scope.permission;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto.ScopePermissionRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto.ScopePermissionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
class ScopePermissionServiceImpl implements ScopePermissionService {

    @Override
    @Transactional
    public ScopePermissionResponse create(Long scopeId, ScopePermissionRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScopePermissionResponse> findAllByScopeId(Long scopeId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScopePermissionResponse> findByScopeIdIn(List<Long> scopes) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScopePermissionResponse> findByScopeNameIn(Set<String> scopes) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ScopePermissionResponse findById(Long scopeId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public ScopePermissionResponse update(Long scopeId, Long id, ScopePermissionRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long scopeId, Long id) {
    }
}
