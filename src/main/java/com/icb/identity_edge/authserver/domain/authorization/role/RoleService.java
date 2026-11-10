package com.icb.identity_edge.authserver.domain.authorization.role;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;

import java.util.List;

public interface RoleService {

    RoleResponse create(RoleRequest dto);

    List<RoleResponse> findAll();

    RoleResponse update(Long id, RoleRequest dto);

    void delete(Long id);

    RoleResponse findByCode(String code);

    RoleResponse findById(Long id);

}
