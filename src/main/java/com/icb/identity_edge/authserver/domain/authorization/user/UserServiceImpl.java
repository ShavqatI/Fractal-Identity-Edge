package com.icb.identity_edge.authserver.domain.authorization.user;


import com.icb.identity_edge.authserver.domain.authorization.user.dto.*;
import com.icb.identity_edge.authserver.domain.authorization.user.role.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class UserServiceImpl implements UserService {

    @Override
    @Transactional
    public User create(UserRequest dto) {
        return null;
    }

    @Override
    public User loadUserByUsername(String username) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return null;
    }

    @Override
    @Transactional
    public User update(Long id, UserRequest dto) {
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
    public User save(User user) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserRole> findActiveRoles(Long id) {
        return null;
    }

    @Override
    public UserResponse toDTO(User user) {
        return null;
    }

    @Override
    public UserCompactResponse toCompactDTO(User user) {
        return null;
    }
}
