package com.icb.identity_edge.gateway.domain.route;

import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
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
 * Calls the route endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/route.yml}
 * ({@code gateway.route.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals. Operations with no endpoint in
 * {@code route.yml} signal {@link UnsupportedOperationException}.
 */
@Service
class RouteServiceImpl implements RouteService {

    private static final String ROUTE = "gateway.route.";

    private final RestClient restClient;
    private final Environment environment;

    RouteServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<RouteResponse> create(RouteRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(RouteResponse.class));
    }

    @Override
    public Mono<RouteResponse> update(Long id, RouteRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(RouteResponse.class));
    }

    @Override
    public Flux<RouteResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<RouteResponse>>() { }), List.of())));
    }

    @Override
    public Flux<RouteResponse> findAllDelegated() {
        return Flux.error(noEndpoint("findAllDelegated"));
    }

    @Override
    public Flux<RouteResponse> findAllM2M() {
        return Flux.error(noEndpoint("findAllM2M"));
    }

    @Override
    public Mono<RouteResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(RouteResponse.class));
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> request("delete", id).retrieve().toBodilessEntity());
    }

    @Override
    public Flux<String> getRoutePredicateParamValues() {
        return Flux.error(noEndpoint("getRoutePredicateParamValues"));
    }

    private static UnsupportedOperationException noEndpoint(String operation) {
        return new UnsupportedOperationException(operation + ": no gateway endpoint is configured in route.yml");
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
