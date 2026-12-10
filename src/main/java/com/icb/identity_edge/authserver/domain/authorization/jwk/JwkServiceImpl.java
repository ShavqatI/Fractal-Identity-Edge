package com.icb.identity_edge.authserver.domain.authorization.jwk;

import com.icb.identity_edge.authserver.domain.authorization.jwk.dto.GeneratedJwkResponse;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Objects;

/**
 * Calls the JWK endpoint of the authorization server ({@code /api/v1/authorization/jwk}) with {@link RestClient}.
 * URLs and HTTP methods come from {@code api-route/authorization-server/jwk.yml}
 * ({@code authorization-server.authorization.jwk.<operation>}). Errors from the server are thrown as
 * {@link org.springframework.web.client.RestClientException}.
 */
@Service
class JwkServiceImpl implements JwkService {

    private static final String ROUTE = "authorization-server.authorization.jwk.";

    private final RestClient restClient;
    private final Environment environment;

    JwkServiceImpl(RestClient.Builder restClientBuilder, Environment environment) {
        this.restClient = restClientBuilder.build();
        this.environment = environment;
    }

    @Override
    public GeneratedJwkResponse generate() {
        return Objects.requireNonNull(request("generate").retrieve().body(GeneratedJwkResponse.class),
                "Empty response from generate key pair");
    }

    /** Starts a request for {@code operation}. */
    private RestClient.RequestBodySpec request(String operation) {
        String url = environment.getRequiredProperty(ROUTE + operation + ".url");
        HttpMethod method = HttpMethod.valueOf(environment.getRequiredProperty(ROUTE + operation + ".method"));
        return restClient.method(method).uri(url);
    }
}
