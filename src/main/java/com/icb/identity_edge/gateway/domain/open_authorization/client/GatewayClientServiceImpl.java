package com.icb.identity_edge.gateway.domain.open_authorization.client;

import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.*;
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
 * Calls the client endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/client.yml}
 * ({@code gateway.open-authorization.client.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayClientServiceImpl implements ClientService {

    private static final String ROUTE = "gateway.open-authorization.client.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayClientServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<ClientResponse> create(ClientRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientResponse.class));
    }

    @Override
    public Mono<ClientResponse> update(Long id, ClientRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientResponse.class));
    }

    @Override
    public Flux<ClientResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<ClientResponse>>() { }), List.of())));
    }

    @Override
    public Mono<ClientResponse> findByClientId(String clientId) {
        return Mono.fromCallable(() -> request("get-by-client-id", clientId).retrieve().body(ClientResponse.class));
    }

    @Override
    public Mono<ClientResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(ClientResponse.class));
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> request("delete", id).retrieve().toBodilessEntity());
    }

    @Override
    public Mono<Void> resetSecret(Long id, ResetSecretRequest dto) {
        return Mono.fromRunnable(() -> request("reset-secret", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().toBodilessEntity());
    }

    @Override
    public Mono<Void> changeSecret(Long id, ChangeSecretRequest dto) {
        return Mono.fromRunnable(() -> request("change-secret", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().toBodilessEntity());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
