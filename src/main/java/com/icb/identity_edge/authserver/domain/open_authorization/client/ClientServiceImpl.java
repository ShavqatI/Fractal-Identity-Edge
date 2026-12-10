package com.icb.identity_edge.authserver.domain.open_authorization.client;

import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the client endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods come from
 * {@code api-route/authorization-server/client.yml} ({@code authorization-server.open-authorization.client.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class ClientServiceImpl implements ClientService {

    private static final String ROUTE = "authorization-server.open-authorization.client.";

    private final RestClient restClient;
    private final Environment environment;

    ClientServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public ClientResponse create(ClientRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientResponse.class), "Empty response from create client");
    }

    @Override
    public ClientResponse update(Long id, ClientRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(ClientResponse.class), "Empty response from update client");
    }

    @Override
    public List<ClientResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<ClientResponse>>() { }), List.of());
    }

    @Override
    public ClientResponse findByClientId(String clientId) {
        return Objects.requireNonNull(request("get-by-client-id", clientId)
                .retrieve().body(ClientResponse.class), "Empty response from get client by client id");
    }

    @Override
    public ClientResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(ClientResponse.class), "Empty response from get client by id");
    }

    @Override
    public void delete(Long id) {
        request("delete", id).retrieve().toBodilessEntity();
    }

    @Override
    public void resetSecret(Long id, ResetSecretRequest dto) {
        request("reset-secret", id).contentType(MediaType.APPLICATION_JSON).body(dto).retrieve().toBodilessEntity();
    }

    @Override
    public void changeSecret(Long id, ChangeSecretRequest dto) {
        request("change-secret", id).contentType(MediaType.APPLICATION_JSON).body(dto).retrieve().toBodilessEntity();
    }

    @Override
    public void lock(Long id) {
        request("lock", id).retrieve().toBodilessEntity();
    }

    /** Also clears the client's failed authentication attempts and any temporary lock on the server. */
    @Override
    public void unlock(Long id) {
        request("unlock", id).retrieve().toBodilessEntity();
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
