package com.icb.identity_edge.gateway.domain.cors;

import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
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
 * Calls the CORS configuration endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/cors-config.yml} ({@code gateway.cors-config.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayCorsConfigServiceImpl implements CorsConfigService {

    private static final String ROUTE = "gateway.cors-config.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayCorsConfigServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<CorsConfigResponse> create(CorsConfigRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(CorsConfigResponse.class));
    }

    @Override
    public Flux<CorsConfigResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<CorsConfigResponse>>() { }), List.of())));
    }

    @Override
    public Mono<CorsConfigResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(CorsConfigResponse.class));
    }

    @Override
    public Mono<CorsConfigResponse> findByOrigin(String origin) {
        return Mono.fromCallable(() -> request("get-by-origin", origin).retrieve().body(CorsConfigResponse.class));
    }

    @Override
    public Mono<CorsConfigResponse> update(Long id, CorsConfigRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(CorsConfigResponse.class));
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
