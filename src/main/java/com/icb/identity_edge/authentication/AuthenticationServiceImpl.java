package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.dto.AuthenticateRequest;
import com.icb.identity_edge.authentication.dto.ErrorResponse;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Calls the SSO {@code authenticate} endpoint with {@link RestClient}. The URL and HTTP method come from
 * {@code api-route/authorization-server/authentication.yml}.
 */
@Service
class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    private final RestClient restClient;
    private final String authenticateUrl;
    private final HttpMethod authenticateMethod;

    AuthenticationServiceImpl(RestClient.Builder restClientBuilder,
                              @Value("${authorization-server.authentication.authenticate.url}") String authenticateUrl,
                              @Value("${authorization-server.authentication.authenticate.method}") String authenticateMethod) {
        this.restClient = restClientBuilder.build();
        this.authenticateUrl = authenticateUrl;
        this.authenticateMethod = HttpMethod.valueOf(authenticateMethod);
    }

    @Override
    public void authenticate(AuthenticateRequest request) {
        try {
            restClient.method(authenticateMethod)
                    .uri(authenticateUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Unauthorized e) {
            @Nullable ErrorResponse error = e.getResponseBodyAs(ErrorResponse.class);
            throw new BadCredentialsException(error == null ? "Invalid credentials" : error.message(), e);
        } catch (RestClientException e) {
            log.warn("SSO authentication request to {} failed for user {}", authenticateUrl, request.username(), e);
            throw new AuthenticationServiceException("SSO is not available", e);
        }
    }
}
