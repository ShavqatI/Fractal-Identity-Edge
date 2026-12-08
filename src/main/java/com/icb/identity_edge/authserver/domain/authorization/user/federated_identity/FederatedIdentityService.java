package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity;

import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;

import java.util.List;

public interface FederatedIdentityService {

    FederatedIdentityResponse create(Long userId, FederatedIdentityRequest dto);
    List<FederatedIdentityResponse> findAllByUserId(Long userId);
    FederatedIdentityResponse findById(Long userId, Long id);
    FederatedIdentityResponse update(Long userId, Long id, FederatedIdentityRequest dto);
    void delete(Long userId, Long id);
}
