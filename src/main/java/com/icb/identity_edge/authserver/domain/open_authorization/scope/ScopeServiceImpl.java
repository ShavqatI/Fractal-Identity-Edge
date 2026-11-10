package com.icb.identity_edge.authserver.domain.open_authorization.scope;


import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ScopeServiceImpl implements ScopeService {

    @Override
    @Transactional
    public Scope create(ScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Scope> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Scope findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Scope findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public Scope update(Long id, ScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public ScopeResponse toDTO(Scope scope) {
        return null;
    }

    @Override
    public void save(Scope scope) {
    }
}
