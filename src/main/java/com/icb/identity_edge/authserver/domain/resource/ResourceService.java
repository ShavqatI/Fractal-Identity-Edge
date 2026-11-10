package com.icb.identity_edge.authserver.domain.resource;


import com.icb.identity_edge.authserver.domain.resource.dto.ResourceRequest;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;

import java.util.List;

public interface ResourceService {

    Resource create(ResourceRequest dto);

    Resource findById(Long id);

    List<Resource> findAll();

    Resource update(Long id, ResourceRequest dto);

    void delete(Long id);

    ResourceResponse toDTO(Resource resource);
}
