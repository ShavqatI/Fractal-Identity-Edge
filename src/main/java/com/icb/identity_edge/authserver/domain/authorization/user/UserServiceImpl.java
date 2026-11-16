package com.icb.identity_edge.authserver.domain.authorization.user;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.*;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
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
 * Calls the user endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods come from
 * {@code api-route/authorization-server/user.yml} ({@code authorization-server.authorization.user.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 * <p>
 * Server behaviour to keep in mind: {@code update} always re-encodes the password it receives and unlocks/enables
 * the account, and it <em>adds</em> the roles in the request to the existing ones.
 */
@Service
class UserServiceImpl implements UserService {

    private static final String ROUTE = "authorization-server.authorization.user.";

    private final RestClient restClient;
    private final Environment environment;

    UserServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public UserResponse create(UserRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(UserResponse.class), "Empty response from create user");
    }

    /** The server has no endpoint for this; same as {@link #findByUsername(String)}. */
    @Override
    public UserResponse loadUserByUsername(String username) {
        return findByUsername(username);
    }

    @Override
    public UserResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(UserResponse.class), "Empty response from get user by id");
    }

    /** The server has no get-by-username endpoint, so this searches the full user list. */
    @Override
    public UserResponse findByUsername(String username) {
        return findAll().stream()
                .filter(user -> user.username().equals(username))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("User with username: " + username + " not found"));
    }

    @Override
    public List<UserResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<UserResponse>>() { }), List.of());
    }

    @Override
    public UserResponse update(Long id, UserRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(UserResponse.class), "Empty response from update user");
    }

    @Override
    public void resetPassword(Long id, ResetPasswordRequest dto) {
        request("reset-password", id).contentType(MediaType.APPLICATION_JSON).body(dto).retrieve().toBodilessEntity();
    }

    @Override
    public void changePassword(Long id, ChangePasswordRequest dto) {
        request("change-password", id).contentType(MediaType.APPLICATION_JSON).body(dto).retrieve().toBodilessEntity();
    }

    @Override
    public void delete(Long id) {
        request("delete", id).retrieve().toBodilessEntity();
    }

    @Override
    public void lockAccount(Long id) {
        request("lock", id).retrieve().toBodilessEntity();
    }

    @Override
    public void unlockAccount(Long id) {
        request("unlock", id).retrieve().toBodilessEntity();
    }

    /** The roles assigned to the user, taken from the user itself (the server has no separate endpoint). */
    @Override
    public List<UserRoleResponse> findActiveRoles(Long id) {
        return Objects.requireNonNullElse(findById(id).roles(), List.of());
    }

    /** Starts a request for {@code operation}; {@code args} fill the {@code %s} placeholders of its URL. */
    private RestClient.RequestBodySpec request(String operation, Object... args) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(String.format(url, args));
    }
}
