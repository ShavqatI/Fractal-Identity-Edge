package com.icb.identity_edge.authserver.domain.authorization.user;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.*;
import com.icb.identity_edge.authserver.domain.authorization.user.role.UserRole;

import java.util.List;

public interface UserService {

    User loadUserByUsername(String username);

    User create(UserRequest dto);

    User findById(Long id);

    User findByUsername(String username);

    List<User> findAll();

    User update(Long id, UserRequest dto);

    void resetPassword(Long id, ResetPasswordRequest dto);

    void changePassword(Long id, ChangePasswordRequest dto);

    void delete(Long id);

    void lockAccount(Long id);

    void unlockAccount(Long id);

    User save(User user);

    List<UserRole> findActiveRoles(Long id);

    UserResponse toDTO(User user);

    UserCompactResponse toCompactDTO(User user);
}
