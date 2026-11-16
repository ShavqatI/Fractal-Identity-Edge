package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting;

import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Calls the token setting endpoints of one client ({@code /api/v1/open-authorization/client/{clientId}/token-setting}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/client.yml}
 * ({@code authorization-server.open-authorization.client.token-setting.<operation>}); the first {@code %s} is the client
 * id, the second the item id. Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class ClientTokenSettingServiceImpl implements ClientTokenSettingService {

    private static final String ROUTE = "authorization-server.open-authorization.client.token-setting.";

    private final RestClient restClient;
    private final Environment environment;

    ClientTokenSettingServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public ClientTokenSettingResponse create(Long clientId, ClientTokenSettingRequest dto) {
        return Objects.requireNonNull(request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientTokenSettingResponse.class), "Empty response from create token setting");
    }

    @Override
    public List<ClientTokenSettingResponse> findAllByClientId(Long clientId) {
        return Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientTokenSettingResponse>>() { }), List.of());
    }

    @Override
    public ClientTokenSettingResponse findById(Long clientId, Long id) {
        return Objects.requireNonNull(request("get-by-id", clientId, id)
                .retrieve().body(ClientTokenSettingResponse.class), "Empty response from get token setting");
    }

    @Override
    public ClientTokenSettingResponse update(Long clientId, Long id, ClientTokenSettingRequest dto) {
        return Objects.requireNonNull(request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientTokenSettingResponse.class), "Empty response from update token setting");
    }

    @Override
    public void delete(Long clientId, Long id) {
        request("delete", clientId, id).retrieve().toBodilessEntity();
    }

    /** The server has no endpoint that converts a request without saving it. */
    @Override
    public ClientTokenSettingResponse toEntity(ClientTokenSettingRequest dto) {
        throw new UnsupportedOperationException("The authorization server has no endpoint for this");
    }

    /** The client's first token setting; the server has no single-setting endpoint, so this reads the list. */
    @Override
    public ClientTokenSettingResponse findByClientId(Long clientId) {
        return findAllByClientId(clientId).stream().findFirst()
                .orElseThrow(() -> new NoSuchElementException("Client " + clientId + " has no token setting"));
    }
    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
