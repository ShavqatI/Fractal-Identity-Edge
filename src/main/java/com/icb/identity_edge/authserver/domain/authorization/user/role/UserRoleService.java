package com.icb.identity_edge.authserver.domain.authorization.user.role;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;

import java.util.List;

public interface UserRoleService {

    UserRoleResponse create(Long userId, UserRoleRequest dto);
    List<UserRoleResponse> findAllByUserId(Long userId);
    UserRoleResponse findById(Long userId, Long id);
    UserRoleResponse update(Long userId, Long id, UserRoleRequest dto);
    void delete(Long userId, Long id);
}
