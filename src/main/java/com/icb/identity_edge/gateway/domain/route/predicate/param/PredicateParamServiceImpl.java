package com.icb.identity_edge.gateway.domain.route.predicate.param;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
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
 * Calls the predicate param endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/route.yml}
 * ({@code gateway.route.predicate.param.<operation>}); the first {@code %s} is the parent id, the second the item id.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class PredicateParamServiceImpl implements PredicateParamService {

    private static final String ROUTE = "gateway.route.predicate.param.";

    private final RestClient restClient;
    private final Environment environment;

    PredicateParamServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<PredicateParamResponse> create(Long routePredicateId, PredicateParamRequest dto) {
        return Mono.fromCallable(() -> request("create", routePredicateId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(PredicateParamResponse.class));
    }

    @Override
    public Flux<PredicateParamResponse> findAllByRoutePredicateId(Long routePredicateId) {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all", routePredicateId)
                .retrieve().body(new ParameterizedTypeReference<List<PredicateParamResponse>>() { }), List.of())));
    }

    @Override
    public Mono<PredicateParamResponse> findById(Long routePredicateId, Long id) {
        return Mono.fromCallable(() -> request("get-by-id", routePredicateId, id).retrieve().body(PredicateParamResponse.class));
    }

    @Override
    public Mono<PredicateParamResponse> update(Long routePredicateId, Long id, PredicateParamRequest dto) {
        return Mono.fromCallable(() -> request("update", routePredicateId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(PredicateParamResponse.class));
    }

    @Override
    public Mono<Void> delete(Long routePredicateId, Long id) {
        return Mono.fromRunnable(() -> request("delete", routePredicateId, id).retrieve().toBodilessEntity());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
