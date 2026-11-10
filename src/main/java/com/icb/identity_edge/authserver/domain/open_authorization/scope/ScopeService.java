package com.icb.identity_edge.authserver.domain.open_authorization.scope;


import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;

import java.util.List;

public interface ScopeService {

    Scope create(ScopeRequest dto);
    List<Scope> findAll();
    Scope findById(Long id);
    Scope findByName(String name);
    Scope update(Long id, ScopeRequest dto);
    void delete(Long id);
    ScopeResponse toDTO(Scope scope);
    void save(Scope scope);
}
