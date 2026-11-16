package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the grant type endpoints of one client ({@code /api/v1/open-authorization/client/{clientId}/authorization-grant-type}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/client.yml}
 * ({@code authorization-server.open-authorization.client.authorization-grant-type.<operation>}); the first {@code %s} is the client
 * id, the second the item id. Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class ClientAuthorizationGrantTypeServiceImpl implements ClientAuthorizationGrantTypeService {

    private static final String ROUTE = "authorization-server.open-authorization.client.authorization-grant-type.";

    private final RestClient restClient;
    private final Environment environment;

    ClientAuthorizationGrantTypeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public ClientAuthorizationGrantTypeResponse create(Long clientId, ClientAuthorizationGrantTypeRequest dto) {
        return Objects.requireNonNull(request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientAuthorizationGrantTypeResponse.class), "Empty response from create grant type");
    }

    @Override
    public List<ClientAuthorizationGrantTypeResponse> findAllByClientId(Long clientId) {
        return Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientAuthorizationGrantTypeResponse>>() { }), List.of());
    }

    @Override
    public ClientAuthorizationGrantTypeResponse findById(Long clientId, Long id) {
        return Objects.requireNonNull(request("get-by-id", clientId, id)
                .retrieve().body(ClientAuthorizationGrantTypeResponse.class), "Empty response from get grant type");
    }

    @Override
    public ClientAuthorizationGrantTypeResponse update(Long clientId, Long id, ClientAuthorizationGrantTypeRequest dto) {
        return Objects.requireNonNull(request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientAuthorizationGrantTypeResponse.class), "Empty response from update grant type");
    }

    @Override
    public void delete(Long clientId, Long id) {
        request("delete", clientId, id).retrieve().toBodilessEntity();
    }

    /** The server has no endpoint that converts a request without saving it. */
    @Override
    public ClientAuthorizationGrantTypeResponse toEntity(ClientAuthorizationGrantTypeRequest dto) {
        throw new UnsupportedOperationException("The authorization server has no endpoint for this");
    }

    /** Same as {@link #findAllByClientId(Long)}. */
    @Override
    public List<ClientAuthorizationGrantTypeResponse> findByClientId(Long clientId) {
        return findAllByClientId(clientId);
    }
    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
