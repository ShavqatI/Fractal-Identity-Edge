package com.icb.identity_edge.authserver.domain.authorization.user;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;

@Service
class UserServiceImpl implements UserService {

    @Override
    @Transactional
    public UserResponse create(UserRequest dto) {
        return null;
    }

    @Override
    public UserResponse loadUserByUsername(String username) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findByUsername(String username) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return null;
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest dto) {
    }

    @Override
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest dto) {
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    @Transactional
    public void lockAccount(Long id) {
    }

    @Override
    @Transactional
    public void unlockAccount(Long id) {
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserRoleResponse> findActiveRoles(Long id) {
        return null;
    }
}
