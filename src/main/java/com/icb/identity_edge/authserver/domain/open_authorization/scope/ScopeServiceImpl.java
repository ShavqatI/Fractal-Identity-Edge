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
    public ScopeResponse create(ScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScopeResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ScopeResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ScopeResponse findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public ScopeResponse update(Long id, ScopeRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }
}
