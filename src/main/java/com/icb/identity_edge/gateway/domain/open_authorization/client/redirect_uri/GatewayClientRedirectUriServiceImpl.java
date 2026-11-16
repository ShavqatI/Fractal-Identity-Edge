package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri;

import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriRequest;
import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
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
 * Calls the client redirect URI endpoints of the gateway. URLs and HTTP methods come from {@code api-route/gateway/client.yml}
 * ({@code gateway.open-authorization.client.redirect-uri.<operation>}); the first {@code %s} is the client id, the second the item id.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class GatewayClientRedirectUriServiceImpl implements ClientRedirectUriService {

    private static final String ROUTE = "gateway.open-authorization.client.redirect-uri.";

    private final RestClient restClient;
    private final Environment environment;

    GatewayClientRedirectUriServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<ClientRedirectUriResponse> create(Long clientId, ClientRedirectUriRequest dto) {
        return Mono.fromCallable(() -> request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientRedirectUriResponse.class));
    }

    @Override
    public Flux<ClientRedirectUriResponse> findAllByClientId(Long clientId) {
        return Flux.defer(() -> Flux.fromIterable(Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientRedirectUriResponse>>() { }), List.of())));
    }

    @Override
    public Mono<ClientRedirectUriResponse> findById(Long clientId, Long id) {
        return Mono.fromCallable(() -> request("get-by-id", clientId, id).retrieve().body(ClientRedirectUriResponse.class));
    }

    @Override
    public Mono<ClientRedirectUriResponse> update(Long clientId, Long id, ClientRedirectUriRequest dto) {
        return Mono.fromCallable(() -> request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientRedirectUriResponse.class));
    }

    @Override
    public Mono<Void> delete(Long clientId, Long id) {
        return Mono.fromRunnable(() -> request("delete", clientId, id).retrieve().toBodilessEntity());
    }

    /**
     * The gateway has no endpoint that filters redirect URIs by type, and {@link ClientRedirectUriResponse} carries no
     * type to filter on, so this signals {@link UnsupportedOperationException}.
     */
    @Override
    public Flux<ClientRedirectUriResponse> findAllByClientIdAndType(Long clientId, RedirectUriType type) {
        return Flux.error(new UnsupportedOperationException(
                "No gateway endpoint lists a client's redirect URIs by type"));
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
