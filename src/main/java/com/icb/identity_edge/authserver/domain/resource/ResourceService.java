package com.icb.identity_edge.authserver.domain.resource;

import com.icb.identity_edge.authserver.domain.resource.dto.ResourceRequest;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;

import java.util.List;

public interface ResourceService {

    ResourceResponse create(ResourceRequest dto);

    ResourceResponse findById(Long id);

    List<ResourceResponse> findAll();

    ResourceResponse update(Long id, ResourceRequest dto);

    void delete(Long id);

}
