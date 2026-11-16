package com.icb.identity_edge.authserver.domain.open_authorization.client.setting;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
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
 * Calls the setting endpoints of one client ({@code /api/v1/open-authorization/client/{clientId}/setting}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/client.yml}
 * ({@code authorization-server.open-authorization.client.setting.<operation>}); the first {@code %s} is the client
 * id, the second the item id. Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class ClientSettingServiceImpl implements ClientSettingService {

    private static final String ROUTE = "authorization-server.open-authorization.client.setting.";

    private final RestClient restClient;
    private final Environment environment;

    ClientSettingServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public ClientSettingResponse create(Long clientId, ClientSettingRequest dto) {
        return Objects.requireNonNull(request("create", clientId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientSettingResponse.class), "Empty response from create setting");
    }

    @Override
    public List<ClientSettingResponse> findAllByClientId(Long clientId) {
        return Objects.requireNonNullElse(request("get-all", clientId)
                .retrieve().body(new ParameterizedTypeReference<List<ClientSettingResponse>>() { }), List.of());
    }

    @Override
    public ClientSettingResponse findById(Long clientId, Long id) {
        return Objects.requireNonNull(request("get-by-id", clientId, id)
                .retrieve().body(ClientSettingResponse.class), "Empty response from get setting");
    }

    @Override
    public ClientSettingResponse update(Long clientId, Long id, ClientSettingRequest dto) {
        return Objects.requireNonNull(request("update", clientId, id).contentType(MediaType.APPLICATION_JSON)
                .body(dto).retrieve().body(ClientSettingResponse.class), "Empty response from update setting");
    }

    @Override
    public void delete(Long clientId, Long id) {
        request("delete", clientId, id).retrieve().toBodilessEntity();
    }

    /** The server has no endpoint that converts a request without saving it. */
    @Override
    public ClientSettingResponse toEntity(ClientSettingRequest dto) {
        throw new UnsupportedOperationException("The authorization server has no endpoint for this");
    }

    /** The client's first setting; the server has no single-setting endpoint, so this reads the list. */
    @Override
    public ClientSettingResponse findByClientId(Long clientId) {
        return findAllByClientId(clientId).stream().findFirst()
                .orElseThrow(() -> new NoSuchElementException("Client " + clientId + " has no setting"));
    }
    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
