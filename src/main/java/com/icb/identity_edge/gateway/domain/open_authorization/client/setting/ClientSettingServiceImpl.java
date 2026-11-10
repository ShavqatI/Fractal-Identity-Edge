package com.icb.identity_edge.gateway.domain.open_authorization.client.setting;


import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
class ClientSettingServiceImpl implements ClientSettingService {

    @Override
    @Transactional
    public Mono<ClientSetting> create(Long clientId, ClientSettingRequest dto) {
        return null;
    }

    @Override
    public Mono<ClientSetting> findByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientSetting> findById(Long clientId, Long id) {
        return null;
    }

    @Override
    public Flux<ClientSetting> findAllByClientId(Long clientId) {
        return null;
    }

    @Override
    public Mono<ClientSetting> update(Long clientId, Long id, ClientSettingRequest dto) {
        return null;
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return null;
    }

    @Override
    public Mono<ClientSettingResponse> toDTO(ClientSetting entity) {
        return null;
    }
}
