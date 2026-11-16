package com.icb.identity_edge.gateway.domain.route.filter.param;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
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
 * Calls the filter param endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/route.yml}
 * ({@code gateway.route.filter.param.<operation>}); the first {@code %s} is the parent id, the second the item id.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class FilterParamServiceImpl implements FilterParamService {

    private static final String ROUTE = "gateway.route.filter.param.";

    private final RestClient restClient;
    private final Environment environment;

    FilterParamServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<FilterParamResponse> create(Long routeFilterId, FilterParamRequest dto) {
        return Mono.fromCallable(() -> request("create", routeFilterId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(FilterParamResponse.class));
    }

    @Override
    public Flux<FilterParamResponse> findAllByRouteFilterId(Long routeFilterId) {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all", routeFilterId)
                .retrieve().body(new ParameterizedTypeReference<List<FilterParamResponse>>() { }), List.of())));
    }

    @Override
    public Mono<FilterParamResponse> findById(Long routeFilterId, Long id) {
        return Mono.fromCallable(() -> request("get-by-id", routeFilterId, id).retrieve().body(FilterParamResponse.class));
    }

    @Override
    public Mono<FilterParamResponse> update(Long routeFilterId, Long id, FilterParamRequest dto) {
        return Mono.fromCallable(() -> request("update", routeFilterId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(FilterParamResponse.class));
    }

    @Override
    public Mono<Void> delete(Long routeFilterId, Long id) {
        return Mono.fromRunnable(() -> request("delete", routeFilterId, id).retrieve().toBodilessEntity());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
