package com.icb.identity_edge.gateway.domain.traffic_log;

import com.icb.identity_edge.gateway.domain.traffic_log.dto.PageResponse;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Calls the traffic log endpoints of the gateway. URLs and HTTP methods come from
 * {@code api-route/gateway/traffic-log.yml} ({@code gateway.traffic-log.<operation>}). The API is
 * read-only: the gateway writes entries itself. Lists are paged ({@code ?page=&size=}, zero-based pages, at most
 * 100 entries per page), newest entry first.
 * <p>
 * The interface is reactive, but this app has no WebClient (no WebFlux), so each call is a blocking
 * {@link RestClient} call made when the {@link Mono} is subscribed. Errors arrive as
 * {@link org.springframework.web.client.RestClientException} signals.
 */
@Service
class TrafficLogServiceImpl implements TrafficLogService {

    private static final String ROUTE = "gateway.traffic-log.";
    private static final ParameterizedTypeReference<PageResponse<TrafficLogResponse>> PAGE =
            new ParameterizedTypeReference<>() { };

    private final RestClient restClient;
    private final Environment environment;

    TrafficLogServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public Mono<PageResponse<TrafficLogResponse>> findAll(int page, int size) {
        return Mono.fromCallable(() -> page(request("get-all", page, size)));
    }

    @Override
    public Mono<TrafficLogResponse> findById(Long id) {
        return Mono.fromCallable(() -> request("get-by-id", null, null, id).retrieve()
                .body(TrafficLogResponse.class));
    }

    /** The URI is the last path segment, so it is encoded as one (its slashes become %2F). */
    @Override
    public Mono<PageResponse<TrafficLogResponse>> findByUri(String uri, int page, int size) {
        String encoded = UriUtils.encodePathSegment(uri, StandardCharsets.UTF_8);
        return Mono.fromCallable(() -> page(request("get-by-uri", page, size, encoded)));
    }

    /** Reads a page; an empty body becomes an empty page. A {@code null} content list becomes an empty one. */
    private static PageResponse<TrafficLogResponse> page(RestClient.RequestBodySpec request) {
        PageResponse<TrafficLogResponse> body = request.retrieve().body(PAGE);
        if (body == null) {
            return new PageResponse<>(List.of(), 0, 0, 0, 0);
        }
        return body.content() != null ? body
                : new PageResponse<>(List.of(), body.page(), body.size(), body.totalElements(), body.totalPages());
    }

    /**
     * Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL, and a
     * non-null {@code page}/{@code size} are added as query parameters. The URL is passed as a {@link URI} so the
     * already-encoded URI argument of {@link #findByUri} is not encoded twice.
     */
    private RestClient.RequestBodySpec request(String operation, Integer page, Integer size, Object... args) {
        String url = String.format(environment.getRequiredProperty(ROUTE + operation + ".url"), args);
        if (page != null && size != null) {
            url += (url.contains("?") ? "&" : "?") + "page=" + page + "&size=" + size;
        }
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(URI.create(url));
    }
}
