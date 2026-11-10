package com.icb.identity_edge.gateway.domain.open_authorization.client.setting;


import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientSettingService {

    Mono<ClientSetting> create(Long clientId, ClientSettingRequest dto);
    Mono<ClientSetting> findByClientId(Long clientId);
    Flux<ClientSetting> findAllByClientId(Long clientId);

    Mono<ClientSetting> findById(Long clientId, Long id);

    Mono<ClientSetting> update(Long clientId, Long id, ClientSettingRequest dto);

    Mono<Void> delete(Long clientId, Long id);

    Mono<ClientSettingResponse> toDTO(ClientSetting entity);
}
