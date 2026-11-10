package com.icb.identity_edge.gateway.domain.open_authorization.client.setting;

import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientSettingService {

    Mono<ClientSettingResponse> create(Long clientId, ClientSettingRequest dto);
    Mono<ClientSettingResponse> findByClientId(Long clientId);
    Flux<ClientSettingResponse> findAllByClientId(Long clientId);

    Mono<ClientSettingResponse> findById(Long clientId, Long id);

    Mono<ClientSettingResponse> update(Long clientId, Long id, ClientSettingRequest dto);

    Mono<Void> delete(Long clientId, Long id);

}
