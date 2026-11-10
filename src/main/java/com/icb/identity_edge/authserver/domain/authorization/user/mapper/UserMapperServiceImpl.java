package com.icb.identity_edge.authserver.domain.authorization.user.mapper;

import com.icb.identity_edge.authserver.domain.authorization.user.User;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserCompactResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import org.springframework.stereotype.Service;




@Service
class UserMapperServiceImpl implements UserMapperService {

    @Override
    public UserResponse toDTO(User user) {
        return null;
    }

    @Override
    public UserCompactResponse toCompactDTO(User user) {
        return null;
    }

    @Override
    public User toEntity(UserRequest dto) {
        return null;
    }

    @Override
    public User toEntity(User user, UserRequest dto) {
        return null;
    }
}
