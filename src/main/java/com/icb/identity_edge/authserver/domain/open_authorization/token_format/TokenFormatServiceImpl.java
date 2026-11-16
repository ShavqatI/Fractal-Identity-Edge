package com.icb.identity_edge.authserver.domain.open_authorization.token_format;

import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the token format endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods come from
 * {@code api-route/authorization-server/token-format.yml}
 * ({@code authorization-server.open-authorization.token-format.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class TokenFormatServiceImpl implements TokenFormatService {

    private static final String ROUTE = "authorization-server.open-authorization.token-format.";

    private final RestClient restClient;
    private final Environment environment;

    TokenFormatServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public TokenFormatResponse create(TokenFormatRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(TokenFormatResponse.class), "Empty response from create token format");
    }

    @Override
    public List<TokenFormatResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<TokenFormatResponse>>() { }), List.of());
    }

    @Override
    public TokenFormatResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(TokenFormatResponse.class), "Empty response from get token format by id");
    }

    @Override
    public TokenFormatResponse findByName(String name) {
        return Objects.requireNonNull(request("get-by-name", name)
                .retrieve().body(TokenFormatResponse.class), "Empty response from get token format by name");
    }

    @Override
    public TokenFormatResponse update(Long id, TokenFormatRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(TokenFormatResponse.class), "Empty response from update token format");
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
