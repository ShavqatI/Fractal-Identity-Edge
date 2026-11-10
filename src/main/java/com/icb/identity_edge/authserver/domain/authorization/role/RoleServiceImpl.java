package com.icb.identity_edge.authserver.domain.authorization.role;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class RoleServiceImpl implements RoleService {

    @Override
    @Transactional
    public RoleResponse create(RoleRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return null;
    }

    @Override
    @Transactional
    public RoleResponse update(Long id, RoleRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse findByCode(String code) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse findById(Long id) {
        return null;
    }
}
