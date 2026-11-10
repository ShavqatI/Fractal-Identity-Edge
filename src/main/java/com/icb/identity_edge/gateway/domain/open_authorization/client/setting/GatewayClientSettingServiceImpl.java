package com.icb.identity_edge.gateway.domain.open_authorization.client.setting;

import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
class GatewayClientSettingServiceImpl implements ClientSettingService {

    @Override
    @Transactional
    public Mono<ClientSettingResponse> create(Long clientId, ClientSettingRequest dto) {
        return null;
    }

    @Override
    public Mono<ClientSettingResponse> findByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientSettingResponse> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    public Flux<ClientSettingResponse> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientSettingResponse> update(Long clientId, Long id, ClientSettingRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }
}
