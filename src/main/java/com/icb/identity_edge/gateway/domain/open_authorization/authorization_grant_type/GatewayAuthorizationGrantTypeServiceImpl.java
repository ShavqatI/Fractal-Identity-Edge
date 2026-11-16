package com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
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
 * Calls the grant type endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/authorization-grant-type.yml} ({@code gateway.open-authorization.authorization-grant-type.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayAuthorizationGrantTypeServiceImpl implements AuthorizationGrantTypeService {

    private static final String ROUTE = "gateway.open-authorization.authorization-grant-type.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayAuthorizationGrantTypeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> create(AuthorizationGrantTypeRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthorizationGrantTypeResponse.class));
    }

    @Override
    public Flux<AuthorizationGrantTypeResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<AuthorizationGrantTypeResponse>>() { }), List.of())));
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(AuthorizationGrantTypeResponse.class));
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> findByName(String name) {
        return Mono.fromCallable(() -> request("get-by-name", name).retrieve().body(AuthorizationGrantTypeResponse.class));
    }

    @Override
    public Mono<AuthorizationGrantTypeResponse> update(Long id, AuthorizationGrantTypeRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthorizationGrantTypeResponse.class));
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
