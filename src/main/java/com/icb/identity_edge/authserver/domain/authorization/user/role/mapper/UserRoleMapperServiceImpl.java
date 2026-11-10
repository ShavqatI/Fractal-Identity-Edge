package com.icb.identity_edge.authserver.domain.authorization.user.role.mapper;

import com.icb.identity_edge.authserver.domain.authorization.user.role.UserRole;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import org.springframework.stereotype.Service;

@Service
class UserRoleMapperServiceImpl implements UserRoleMapperService {

    @Override
    public UserRoleResponse toDTO(UserRole userRole) {
        return null;
    }

    @Override
    public UserRole toEntity(UserRoleRequest dto) {
        return null;
    }

    @Override
    public UserRole toEntity(UserRole userRole, UserRoleRequest dto) {
        return null;
    }
}
