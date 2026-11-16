package com.icb.identity_edge.gateway.domain.traffic_log;

import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogRequest;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * Calls the traffic log endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/traffic-log.yml} ({@code gateway.traffic-log.<operation>}).
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono}/{@link Flux} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class TrafficLogServiceImpl implements TrafficLogService {

    private static final String ROUTE = "gateway.traffic-log.";
    private static final ParameterizedTypeReference<List<TrafficLogResponse>> LIST =
            new ParameterizedTypeReference<>() { };

    private final RestClient restClient;
    private final Environment environment;

    TrafficLogServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<TrafficLogResponse> create(TrafficLogRequest dto) {
        return Mono.fromCallable(() -> request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(TrafficLogResponse.class));
    }

    @Override
    public Flux<TrafficLogResponse> findAll() {
        return Flux.defer(() -> Flux.fromIterable(
                Objects.requireNonNullElse(request("get-all").retrieve().body(LIST), List.of())));
    }

    @Override
    public Mono<TrafficLogResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", id).retrieve().body(TrafficLogResponse.class));
    }

    /** The URI is sent as a query parameter, so it is URL-encoded. */
    @Override
    public Flux<TrafficLogResponse> findByUri(String uri) {
        String encoded = URLEncoder.encode(uri, StandardCharsets.UTF_8);
        return Flux.defer(() -> Flux.fromIterable(
                Objects.requireNonNullElse(request("get-by-uri", encoded).retrieve().body(LIST), List.of())));
    }

    /**
     * Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. The URL is
     * passed as a {@link URI} so the already-encoded URI argument of {@link #findByUri} is not encoded twice.
     */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(URI.create(String.format(url, args)));
    }
}
