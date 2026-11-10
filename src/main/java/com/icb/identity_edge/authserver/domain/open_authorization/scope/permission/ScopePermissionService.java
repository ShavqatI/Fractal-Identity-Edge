package com.icb.identity_edge.authserver.domain.open_authorization.scope.permission;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto.ScopePermissionRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto.ScopePermissionResponse;

import java.util.List;
import java.util.Set;

public interface ScopePermissionService {

    ScopePermission create(Long scopeId, ScopePermissionRequest dto);

    List<ScopePermission> findAllByScopeId(Long scopeId);
    List<ScopePermission> findByScopeIdIn(List<Long> scopes);
    List<ScopePermission> findByScopeNameIn(Set<String> scopes);
    ScopePermission findById(Long scopeId, Long id);

    ScopePermission update(Long scopeId, Long id, ScopePermissionRequest dto);

    void delete(Long scopeId, Long id);

    ScopePermissionResponse toDTO(ScopePermission permission);
}
