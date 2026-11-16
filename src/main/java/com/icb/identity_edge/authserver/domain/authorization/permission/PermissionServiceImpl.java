package com.icb.identity_edge.authserver.domain.authorization.permission;

import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionRequest;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Calls the permission endpoints of the authorization server with {@link RestClient}. URLs and HTTP methods come from
 * {@code api-route/authorization-server/permission.yml} ({@code authorization-server.authorization.permission.<operation>}).
 * Errors from the server are thrown as {@link org.springframework.web.client.RestClientException}.
 */
@Service
class PermissionServiceImpl implements PermissionService {

    private static final String ROUTE = "authorization-server.authorization.permission.";

    private final RestClient restClient;
    private final Environment environment;

    PermissionServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public PermissionResponse create(PermissionRequest dto) {
        return Objects.requireNonNull(request("create").contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(PermissionResponse.class), "Empty response from create permission");
    }

    @Override
    public PermissionResponse findById(Long id) {
        return Objects.requireNonNull(request("get-by-id", id)
                .retrieve().body(PermissionResponse.class), "Empty response from get permission by id");
    }

    @Override
    public List<PermissionResponse> findAll() {
        return Objects.requireNonNullElse(request("get-all")
                .retrieve().body(new ParameterizedTypeReference<List<PermissionResponse>>() { }), List.of());
    }

    /** The server has no endpoint for this, so this filters the full permission list. */
    @Override
    public List<PermissionResponse> findAllByRoleId(Long roleId) {
        return findAll().stream()
                .filter(permission -> permission.role() != null && roleId.equals(permission.role().id()))
                .toList();
    }

    @Override
    public PermissionResponse update(Long id, PermissionRequest dto) {
        return Objects.requireNonNull(request("update", id).contentType(MediaType.APPLICATION_JSON).body(dto)
                .retrieve().body(PermissionResponse.class), "Empty response from update permission");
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
