package com.icb.identity_edge.authserver.domain.authorization.user.role;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the role-assignment endpoints of one user ({@code /api/v1/authorization/user/{userId}/role}) with
 * {@link RestClient}. URLs and HTTP methods come from {@code api-route/authorization-server/user.yml}
 * ({@code authorization-server.authorization.user.role.<operation>}); the first {@code %s} is the user id, the second
 * the assignment id. Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class UserRoleServiceImpl implements UserRoleService {

    private static final String ROUTE = "authorization-server.authorization.user.role.";

    private final RestClient restClient;
    private final Environment environment;

    UserRoleServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public UserRoleResponse create(Long userId, UserRoleRequest dto) {
        return Objects.requireNonNull(request("create", userId).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(UserRoleResponse.class), "Empty response from assign role");
    }

    @Override
    public List<UserRoleResponse> findAllByUserId(Long userId) {
        return Objects.requireNonNullElse(request("get-all", userId)
                .retrieve().body(new ParameterizedTypeReference<List<UserRoleResponse>>() { }), List.of());
    }

    @Override
    public UserRoleResponse findById(Long userId, Long id) {
        return Objects.requireNonNull(request("get-by-id", userId, id)
                .retrieve().body(UserRoleResponse.class), "Empty response from get user role");
    }

    @Override
    public UserRoleResponse update(Long userId, Long id, UserRoleRequest dto) {
        return Objects.requireNonNull(request("update", userId, id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(UserRoleResponse.class), "Empty response from update user role");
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
