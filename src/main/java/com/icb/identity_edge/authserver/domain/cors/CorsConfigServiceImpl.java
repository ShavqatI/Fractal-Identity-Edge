package com.icb.identity_edge.authserver.domain.cors;

import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the CORS configuration endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods
 * come from {@code api-route/authorization-server/cors-config.yml}
 * ({@code authorization-server.open-authorization.cors-config.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class CorsConfigServiceImpl implements CorsConfigService {

    private static final String ROUTE = "authorization-server.open-authorization.cors-config.";

    private final RestClient restClient;
    private final Environment environment;

    CorsConfigServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public CorsConfigResponse create(CorsConfigRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(CorsConfigResponse.class), "Empty response from create CORS origin");
    }

    @Override
    public List<CorsConfigResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<CorsConfigResponse>>() { }), List.of());
    }

    @Override
    public CorsConfigResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(CorsConfigResponse.class), "Empty response from get CORS origin by id");
    }

    @Override
    public CorsConfigResponse findByOrigin(String origin) {
        return Objects.requireNonNull(request("get-by-origin", origin)
                .retrieve().body(CorsConfigResponse.class), "Empty response from get CORS origin by origin");
    }

    @Override
    public CorsConfigResponse update(Long id, CorsConfigRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(CorsConfigResponse.class), "Empty response from update CORS origin");
    }

    @Override
    public void delete(Long id) {
        request("delete", id).retrieve().toBodilessEntity();
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
