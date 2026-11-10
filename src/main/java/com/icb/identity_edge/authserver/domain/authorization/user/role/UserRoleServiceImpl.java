package com.icb.identity_edge.authserver.domain.authorization.user.role;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class UserRoleServiceImpl implements UserRoleService {

    @Override
    @Transactional
    public UserRole create(Long userId, UserRoleRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserRole> findAllByUserId(Long userId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public UserRole findById(Long userId, Long id) {
        return null;
    }

    @Override
    @Transactional
    public UserRole update(Long userId, Long id, UserRoleRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
    }

    @Override
    public UserRoleResponse toDTO(UserRole userRole) {
        return null;
    }
}
