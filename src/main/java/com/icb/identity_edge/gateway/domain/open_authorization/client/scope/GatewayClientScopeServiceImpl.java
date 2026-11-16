package com.icb.identity_edge.gateway.domain.open_authorization.client.scope;

import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;

/**
 * Calls the client scope endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/client.yml}
 * ({@code gateway.open-authorization.client.scope.<operation>}); the first {@code %s} is the client id, the second the item id.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayClientScopeServiceImpl implements ClientScopeService {

    private static final String ROUTE = "gateway.open-authorization.client.scope.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayClientScopeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<ClientScopeResponse> create(Long clientId, ClientScopeRequest dto) {
        return Mono.fromCallable(() -> request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientScopeResponse.class));
    }

    @Override
    public Flux<ClientScopeResponse> findAllByClientId(Long clientId) {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientScopeResponse>>() { }), List.of())));
    }

    @Override
    public Mono<ClientScopeResponse> findById(Long clientId, Long id) {
        return Mono.fromCallable(() -> request("get-by-id", clientId, id).retrieve().body(ClientScopeResponse.class));
    }

    @Override
    public Mono<ClientScopeResponse> update(Long clientId, Long id, ClientScopeRequest dto) {
        return Mono.fromCallable(() -> request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientScopeResponse.class));
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return Mono.fromRunnable(() -> request("delete", clientId, id).retrieve().toBodilessEntity());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
