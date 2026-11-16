package com.icb.identity_edge.gateway.domain.route.filter;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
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
 * Calls the route filter endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/route.yml}
 * ({@code gateway.route.filter.<operation>}); the first {@code %s} is the parent id, the second the item id.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class RouteFilterServiceImpl implements RouteFilterService {

    private static final String ROUTE = "gateway.route.filter.";

    private final RestClient restClient;
    private final Environment environment;

    RouteFilterServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<RouteFilterResponse> create(Long routeId, RouteFilterRequest dto) {
        return Mono.fromCallable(() -> request("create", routeId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(RouteFilterResponse.class));
    }

    @Override
    public Flux<RouteFilterResponse> findAllByRouteId(Long routeId) {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all", routeId)
                .retrieve().body(new ParameterizedTypeReference<List<RouteFilterResponse>>() { }), List.of())));
    }

    @Override
    public Mono<RouteFilterResponse> findById(Long routeId, Long id) {
        return Mono.fromCallable(() -> request("get-by-id", routeId, id).retrieve().body(RouteFilterResponse.class));
    }

    @Override
    public Mono<RouteFilterResponse> update(Long routeId, Long id, RouteFilterRequest dto) {
        return Mono.fromCallable(() -> request("update", routeId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(RouteFilterResponse.class));
    }

    @Override
    public Mono<Void> delete(Long routeId, Long id) {
        return Mono.fromRunnable(() -> request("delete", routeId, id).retrieve().toBodilessEntity());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
