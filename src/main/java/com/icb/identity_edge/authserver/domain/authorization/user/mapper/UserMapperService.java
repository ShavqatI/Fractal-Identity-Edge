package com.icb.identity_edge.authserver.domain.authorization.user.mapper;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;

public interface UserMapperService {

    UserResponse toEntity(UserRequest dto);

}