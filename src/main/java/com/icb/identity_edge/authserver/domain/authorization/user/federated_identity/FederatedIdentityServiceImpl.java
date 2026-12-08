package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity;

import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the federated-identity endpoints of one user ({@code /api/v1/authorization/user/{userId}/federated-identity})
 * with {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/user.yml}
 * ({@code authorization-server.authorization.user.federated-identity.<operation>}); the first {@code %s} is the user
 * id, the second the identity id. Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class FederatedIdentityServiceImpl implements FederatedIdentityService {

    private static final String ROUTE = "authorization-server.authorization.user.federated-identity.";

    private final RestClient restClient;
    private final Environment environment;

    FederatedIdentityServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public FederatedIdentityResponse create(Long userId, FederatedIdentityRequest dto) {
        return Objects.requireNonNull(request("create", userId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(FederatedIdentityResponse.class), "Empty response from create federated identity");
    }

    @Override
    public List<FederatedIdentityResponse> findAllByUserId(Long userId) {
        return Objects.requireNonNullElse(request("get-all", userId)
                .retrieve().body(new ParameterizedTypeReference<List<FederatedIdentityResponse>>() { }), List.of());
    }

    @Override
    public FederatedIdentityResponse findById(Long userId, Long id) {
        return Objects.requireNonNull(request("get-by-id", userId, id)
                .retrieve().body(FederatedIdentityResponse.class), "Empty response from get federated identity");
    }

    @Override
    public FederatedIdentityResponse update(Long userId, Long id, FederatedIdentityRequest dto) {
        return Objects.requireNonNull(request("update", userId, id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(FederatedIdentityResponse.class), "Empty response from update federated identity");
    }

    @Override
    public void delete(Long userId, Long id) {
        request("delete", userId, id).retrieve().toBodilessEntity();
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
