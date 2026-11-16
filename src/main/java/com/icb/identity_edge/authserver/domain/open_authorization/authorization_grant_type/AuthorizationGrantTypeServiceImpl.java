package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type;

import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the grant type endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods come from
 * {@code api-route/authorization-server/authorization-grant-type.yml}
 * ({@code authorization-server.open-authorization.authorization-grant-type.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class AuthorizationGrantTypeServiceImpl implements AuthorizationGrantTypeService {

    private static final String ROUTE = "authorization-server.open-authorization.authorization-grant-type.";

    private final RestClient restClient;
    private final Environment environment;

    AuthorizationGrantTypeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public AuthorizationGrantTypeResponse create(AuthorizationGrantTypeRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthorizationGrantTypeResponse.class), "Empty response from create grant type");
    }

    @Override
    public List<AuthorizationGrantTypeResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<AuthorizationGrantTypeResponse>>() { }), List.of());
    }

    @Override
    public AuthorizationGrantTypeResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(AuthorizationGrantTypeResponse.class), "Empty response from get grant type by id");
    }

    @Override
    public AuthorizationGrantTypeResponse findByName(String name) {
        return Objects.requireNonNull(request("get-by-name", name)
                .retrieve().body(AuthorizationGrantTypeResponse.class), "Empty response from get grant type by name");
    }

    @Override
    public AuthorizationGrantTypeResponse update(Long id, AuthorizationGrantTypeRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(AuthorizationGrantTypeResponse.class), "Empty response from update grant type");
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
