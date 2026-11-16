package com.icb.identity_edge.gateway.domain.route.predicate;

import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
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
 * Calls the route predicate endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/route.yml}
 * ({@code gateway.route.predicate.<operation>}); the first {@code %s} is the parent id, the second the item id.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class RoutePredicateServiceImpl implements RoutePredicateService {

    private static final String ROUTE = "gateway.route.predicate.";

    private final RestClient restClient;
    private final Environment environment;

    RoutePredicateServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<RoutePredicateResponse> create(Long routeId, RoutePredicateRequest dto) {
        return Mono.fromCallable(() -> request("create", routeId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(RoutePredicateResponse.class));
    }

    @Override
    public Flux<RoutePredicateResponse> findAllByRouteId(Long routeId) {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all", routeId)
                .retrieve().body(new ParameterizedTypeReference<List<RoutePredicateResponse>>() { }), List.of())));
    }

    @Override
    public Mono<RoutePredicateResponse> findById(Long routeId, Long id) {
        return Mono.fromCallable(() -> request("get-by-id", routeId, id).retrieve().body(RoutePredicateResponse.class));
    }

    @Override
    public Mono<RoutePredicateResponse> update(Long routeId, Long id, RoutePredicateRequest dto) {
        return Mono.fromCallable(() -> request("update", routeId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(RoutePredicateResponse.class));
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
