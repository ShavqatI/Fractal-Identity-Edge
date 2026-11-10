package com.icb.identity_edge.authserver.domain.resource;

import com.icb.identity_edge.authserver.domain.resource.dto.ResourceRequest;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class ResourceServiceImpl implements ResourceService {

    @Override
    @Transactional
    public ResourceResponse create(ResourceRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public ResourceResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResourceResponse> findAll() {
        return null;
    }

    @Override
    @Transactional
    public ResourceResponse update(Long id, ResourceRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }
}
