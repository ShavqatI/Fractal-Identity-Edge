package com.icb.identity_edge.authserver.domain.open_authorization.scope.permission;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto.ScopePermissionRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.permission.dto.ScopePermissionResponse;

import java.util.List;
import java.util.Set;

public interface ScopePermissionService {

    ScopePermissionResponse create(Long scopeId, ScopePermissionRequest dto);

    List<ScopePermissionResponse> findAllByScopeId(Long scopeId);
    List<ScopePermissionResponse> findByScopeIdIn(List<Long> scopes);
    List<ScopePermissionResponse> findByScopeNameIn(Set<String> scopes);
    ScopePermissionResponse findById(Long scopeId, Long id);

    ScopePermissionResponse update(Long scopeId, Long id, ScopePermissionRequest dto);

    void delete(Long scopeId, Long id);

}
