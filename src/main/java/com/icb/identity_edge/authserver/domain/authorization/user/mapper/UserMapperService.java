package com.icb.identity_edge.authserver.domain.authorization.user.mapper;

import com.icb.identity_edge.authserver.domain.authorization.user.User;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserCompactResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;

public interface UserMapperService {
    UserResponse toDTO(User user);
    UserCompactResponse toCompactDTO(User user);

    User toEntity(UserRequest dto);

    User toEntity(User user, UserRequest dto);
}