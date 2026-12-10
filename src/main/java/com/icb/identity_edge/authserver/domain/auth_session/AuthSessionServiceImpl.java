package com.icb.identity_edge.authserver.domain.auth_session;

import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionFilter;
import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionResponse;
import com.icb.identity_edge.authserver.domain.auth_session.dto.PagedResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Calls the sign-in history endpoints of the authorization server ({@code /api/v1/authorization/auth-session}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/auth-session.yml}
 * ({@code authorization-server.authorization.auth-session.<operation>}). Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class AuthSessionServiceImpl implements AuthSessionService {

    private static final String ROUTE = "authorization-server.authorization.auth-session.";

    private final RestClient restClient;
    private final Environment environment;

    AuthSessionServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public PagedResponse<AuthSessionResponse> findAll(AuthSessionFilter filter, int page, int size) {
        URI uri = listUri(property("get-all", "url"), filter, page, size);
        return Objects.requireNonNullElse(restClient.method(method("get-all")).uri(uri).retrieve()
                        .body(new ParameterizedTypeReference<PagedResponse<AuthSessionResponse>>() { }),
                new PagedResponse<>(null, null));
    }

    @Override
    public AuthSessionResponse findById(Long id) {
        return Objects.requireNonNull(restClient.method(method("get-by-id"))
                .uri(String.format(property("get-by-id", "url"), id))
                .retrieve().body(AuthSessionResponse.class), "Empty response from get sign-in attempt");
    }

    /**
     * {@code baseUrl} with the filter, page and sort as query parameters, fully encoded. Empty filters are left out;
     * the list is always sorted newest first.
     */
    static URI listUri(String baseUrl, AuthSessionFilter filter, int page, int size) {
        Map<String, Object> params = new LinkedHashMap<>();
        putIfPresent(params, "principalType", filter.principalType() == null ? null : filter.principalType().name());
        putIfPresent(params, "principalName", filter.principalName());
        putIfPresent(params, "status", filter.status() == null ? null : filter.status().name());
        putIfPresent(params, "host", filter.host());
        putIfPresent(params, "from", filter.from() == null ? null
                : DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(filter.from()));
        putIfPresent(params, "to", filter.to() == null ? null
                : DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(filter.to()));
        params.put("page", page);
        params.put("size", size);
        params.put("sort", "createdDate,desc");

        var builder = UriComponentsBuilder.fromUriString(baseUrl);
        params.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
        // Encoding the template and then expanding encodes the values strictly (e.g. "+" and "&" in a name).
        return builder.encode().buildAndExpand(params).toUri();
    }

    private static void putIfPresent(Map<String, Object> params, String name, @Nullable String value) {
        if (value != null && !value.isBlank()) {
            params.put(name, value.strip());
        }
    }

    private String property(String operation, String key) {
        return environment.getRequiredProperty(ROUTE + operation + "." + key);
    }

    private HttpMethod method(String operation) {
        return HttpMethod.valueOf(property(operation, "method"));
    }
}
