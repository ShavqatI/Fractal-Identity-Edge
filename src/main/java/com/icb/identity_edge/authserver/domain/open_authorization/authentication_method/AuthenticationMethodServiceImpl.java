package com.icb.identity_edge.authserver.domain.open_authorization.authentication_method;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the authentication method endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods come from
 * {@code api-route/authorization-server/authentication-method.yml}
 * ({@code authorization-server.open-authorization.authentication-method.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class AuthenticationMethodServiceImpl implements AuthenticationMethodService {

    private static final String ROUTE = "authorization-server.open-authorization.authentication-method.";

    private final RestClient restClient;
    private final Environment environment;

    AuthenticationMethodServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public AuthenticationMethodResponse create(AuthenticationMethodRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthenticationMethodResponse.class), "Empty response from create authentication method");
    }

    @Override
    public List<AuthenticationMethodResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<AuthenticationMethodResponse>>() { }), List.of());
    }

    @Override
    public AuthenticationMethodResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(AuthenticationMethodResponse.class), "Empty response from get authentication method by id");
    }

    @Override
    public AuthenticationMethodResponse findByName(String name) {
        return Objects.requireNonNull(request("get-by-name", name)
                .retrieve().body(AuthenticationMethodResponse.class), "Empty response from get authentication method by name");
    }

    @Override
    public AuthenticationMethodResponse update(Long id, AuthenticationMethodRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthenticationMethodResponse.class), "Empty response from update authentication method");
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
