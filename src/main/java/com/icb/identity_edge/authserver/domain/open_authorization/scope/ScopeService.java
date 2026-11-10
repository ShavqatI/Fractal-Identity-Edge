package com.icb.identity_edge.authserver.domain.open_authorization.scope;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;

import java.util.List;

public interface ScopeService {

    ScopeResponse create(ScopeRequest dto);
    List<ScopeResponse> findAll();
    ScopeResponse findById(Long id);
    ScopeResponse findByName(String name);
    ScopeResponse update(Long id, ScopeRequest dto);
    void delete(Long id);
}
