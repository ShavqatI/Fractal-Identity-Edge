package com.icb.identity_edge.authserver.domain.authorization.role;


import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;

import java.util.List;

public interface RoleService {

    Role create(RoleRequest dto);

    List<Role> findAll();

    Role update(Long id, RoleRequest dto);

    void delete(Long id);

    Role findByCode(String code);

    Role findById(Long id);

    RoleResponse toDTO(Role role);

}
