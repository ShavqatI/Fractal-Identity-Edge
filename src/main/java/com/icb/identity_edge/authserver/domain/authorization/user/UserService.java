package com.icb.identity_edge.authserver.domain.authorization.user;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.*;

import java.util.List;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;

public interface UserService {

    UserResponse loadUserByUsername(String username);

    UserResponse create(UserRequest dto);

    UserResponse findById(Long id);

    UserResponse findByUsername(String username);

    List<UserResponse> findAll();

    UserResponse update(Long id, UserRequest dto);

    void resetPassword(Long id, ResetPasswordRequest dto);

    void changePassword(Long id, ChangePasswordRequest dto);

    void delete(Long id);

    void lockAccount(Long id);

    void unlockAccount(Long id);

    List<UserRoleResponse> findActiveRoles(Long id);

}
