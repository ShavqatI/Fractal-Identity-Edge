package com.icb.identity_edge.gateway.domain.route.predicate.type;

import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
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
 * Calls the predicate type endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/route-types.yml} ({@code gateway.predicate-type.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class PredicateTypeServiceImpl implements PredicateTypeService {

    private static final String ROUTE = "gateway.predicate-type.";

    private final RestClient restClient;
    private final Environment environment;

    PredicateTypeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<PredicateTypeResponse> create(PredicateTypeRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(PredicateTypeResponse.class));
    }

    @Override
    public Flux<PredicateTypeResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<PredicateTypeResponse>>() { }), List.of())));
    }

    @Override
    public Mono<PredicateTypeResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(PredicateTypeResponse.class));
    }

    @Override
    public Mono<PredicateTypeResponse> findByName(String name) {
        return Mono.fromCallable(() -> request("get-by-name", name).retrieve().body(PredicateTypeResponse.class));
    }

    @Override
    public Mono<PredicateTypeResponse> update(Long id, PredicateTypeRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(PredicateTypeResponse.class));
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
