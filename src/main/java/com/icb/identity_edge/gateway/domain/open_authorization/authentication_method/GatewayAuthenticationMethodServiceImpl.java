package com.icb.identity_edge.gateway.domain.open_authorization.authentication_method;

import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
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
 * Calls the authentication method endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/authentication-method.yml} ({@code gateway.open-authorization.authentication-method.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayAuthenticationMethodServiceImpl implements AuthenticationMethodService {

    private static final String ROUTE = "gateway.open-authorization.authentication-method.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayAuthenticationMethodServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<AuthenticationMethodResponse> create(AuthenticationMethodRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthenticationMethodResponse.class));
    }

    @Override
    public Flux<AuthenticationMethodResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<AuthenticationMethodResponse>>() { }), List.of())));
    }

    @Override
    public Mono<AuthenticationMethodResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(AuthenticationMethodResponse.class));
    }

    @Override
    public Mono<AuthenticationMethodResponse> findByName(String name) {
        return Mono.fromCallable(() -> request("get-by-name", name).retrieve().body(AuthenticationMethodResponse.class));
    }

    @Override
    public Mono<AuthenticationMethodResponse> update(Long id, AuthenticationMethodRequest dto) {
        return Mono.fromCallable(() -> request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthenticationMethodResponse.class));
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
