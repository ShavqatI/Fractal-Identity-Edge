package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the authentication method endpoints of one client ({@code /api/v1/open-authorization/client/{clientId}/authentication-method}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/client.yml}
 * ({@code authorization-server.open-authorization.client.authentication-method.<operation>}); the first {@code %s} is the client
 * id, the second the item id. Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class ClientAuthenticationMethodServiceImpl implements ClientAuthenticationMethodService {

    private static final String ROUTE = "authorization-server.open-authorization.client.authentication-method.";

    private final RestClient restClient;
    private final Environment environment;

    ClientAuthenticationMethodServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public ClientAuthenticationMethodResponse create(Long clientId, ClientAuthenticationMethodRequest dto) {
        return Objects.requireNonNull(request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientAuthenticationMethodResponse.class), "Empty response from create authentication method");
    }

    @Override
    public List<ClientAuthenticationMethodResponse> findAllByClientId(Long clientId) {
        return Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientAuthenticationMethodResponse>>() { }), List.of());
    }

    @Override
    public ClientAuthenticationMethodResponse findById(Long clientId, Long id) {
        return Objects.requireNonNull(request("get-by-id", clientId, id)
                .retrieve().body(ClientAuthenticationMethodResponse.class), "Empty response from get authentication method");
    }

    @Override
    public ClientAuthenticationMethodResponse update(Long clientId, Long id, ClientAuthenticationMethodRequest dto) {
        return Objects.requireNonNull(request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientAuthenticationMethodResponse.class), "Empty response from update authentication method");
    }

    @Override
    public void delete(Long clientId, Long id) {
        request("delete", clientId, id).retrieve().toBodilessEntity();
    }

    /** The server has no endpoint that converts a request without saving it. */
    @Override
    public ClientAuthenticationMethodResponse toEntity(ClientAuthenticationMethodRequest dto) {
        throw new UnsupportedOperationException("The authorization server has no endpoint for this");
    }
    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
