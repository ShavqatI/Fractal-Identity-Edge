package com.icb.identity_edge.authserver.domain.authorization.user.mapper;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import org.springframework.stereotype.Service;

@Service
class UserMapperServiceImpl implements UserMapperService {

    @Override
    public UserResponse toEntity(UserRequest dto) {
        return null;
    }
}
