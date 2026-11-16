package com.icb.identity_edge.authserver.domain.open_authorization.client.scope;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the scope endpoints of one client ({@code /api/v1/open-authorization/client/{clientId}/scope}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/client.yml}
 * ({@code authorization-server.open-authorization.client.scope.<operation>}); the first {@code %s} is the client
 * id, the second the item id. Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class ClientScopeServiceImpl implements ClientScopeService {

    private static final String ROUTE = "authorization-server.open-authorization.client.scope.";

    private final RestClient restClient;
    private final Environment environment;

    ClientScopeServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public ClientScopeResponse create(Long clientId, ClientScopeRequest dto) {
        return Objects.requireNonNull(request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientScopeResponse.class), "Empty response from create scope");
    }

    @Override
    public List<ClientScopeResponse> findAllByClientId(Long clientId) {
        return Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientScopeResponse>>() { }), List.of());
    }

    @Override
    public ClientScopeResponse findById(Long clientId, Long id) {
        return Objects.requireNonNull(request("get-by-id", clientId, id)
                .retrieve().body(ClientScopeResponse.class), "Empty response from get scope");
    }

    @Override
    public ClientScopeResponse update(Long clientId, Long id, ClientScopeRequest dto) {
        return Objects.requireNonNull(request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientScopeResponse.class), "Empty response from update scope");
    }

    @Override
    public void delete(Long clientId, Long id) {
        request("delete", clientId, id).retrieve().toBodilessEntity();
    }

    /** The server has no endpoint that converts a request without saving it. */
    @Override
    public ClientScopeResponse toEntity(ClientScopeRequest dto) {
        throw new UnsupportedOperationException("The authorization server has no endpoint for this");
    }
    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
