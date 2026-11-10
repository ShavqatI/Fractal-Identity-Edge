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
    public Role create(RoleRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> findAll() {
        return null;
    }

    @Override
    @Transactional
    public Role update(Long id, RoleRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    @Transactional(readOnly = true)
    public Role findByCode(String code) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Role findById(Long id) {
        return null;
    }

    @Override
    public RoleResponse toDTO(Role role) {
        return null;
    }
}
