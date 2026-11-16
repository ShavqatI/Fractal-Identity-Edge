package com.icb.identity_edge.gateway.domain.open_authorization.scope;

import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeResponse;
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
 * Calls the scope endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/scope.yml} ({@code gateway.open-authorization.scope.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayScopeServiceImpl implements ScopeService {

    private static final String ROUTE = "gateway.open-authorization.scope.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayScopeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<ScopeResponse> create(ScopeRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ScopeResponse.class));
    }

    @Override
    public Flux<ScopeResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<ScopeResponse>>() { }), List.of())));
    }

    @Override
    public Mono<ScopeResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(ScopeResponse.class));
    }

    @Override
    public Mono<ScopeResponse> findByName(String name) {
        return Mono.fromCallable(() -> request("get-by-name", name).retrieve().body(ScopeResponse.class));
    }

    @Override
    public Mono<ScopeResponse> update(Long id, ScopeRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ScopeResponse.class));
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> request("delete", id).retrieve().toBodilessEntity());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
