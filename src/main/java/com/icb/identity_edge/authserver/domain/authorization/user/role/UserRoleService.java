package com.icb.identity_edge.authserver.domain.authorization.user.role;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;

import java.util.List;

public interface UserRoleService {

    UseRole create(Long userId, UserRoleRequest dto);
    List<UserRole> findAllByUserId(Long userId);
    UserRole findById(Long userId, Long id);
    UserRole update(Long userId, Long id, UserRoleRequest dto);
    void delete(Long userId, Long id);
    UserRoleResponse toDTO(UserRole userRole);
}
