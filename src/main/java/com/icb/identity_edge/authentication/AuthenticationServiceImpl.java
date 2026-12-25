package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.dto.AuthenticateRequest;
import com.icb.identity_edge.authentication.dto.ErrorResponse;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Runs the OAuth2 authorization code flow against the SSO with {@link RestClient}, on the server, so the user only
 * sees the identity-edge login form: {@code authenticate} opens an SSO session, {@code authorize} returns a one-time
 * code for that session, and {@code token} exchanges the code for the user's access token. The URLs and the OAuth
 * client come from {@code api-route/authorization-server/authentication.yml}.
 */
@Service
class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RestClient restClient;
    private final String authenticateUrl;
    private final HttpMethod authenticateMethod;
    private final String authorizeUrl;
    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;

    AuthenticationServiceImpl(RestClient.Builder restClientBuilder,
                              @Value("${authorization-server.authentication.authenticate.url}") String authenticateUrl,
                              @Value("${authorization-server.authentication.authenticate.method}") String authenticateMethod,
                              @Value("${authorization-server.authentication.authorize.url}") String authorizeUrl,
                              @Value("${authorization-server.authentication.token.url}") String tokenUrl,
                              @Value("${authorization-server.authentication.client.client-id}") String clientId,
                              @Value("${authorization-server.authentication.client.client-secret}") String clientSecret,
                              @Value("${authorization-server.authentication.client.redirect-uri}") String redirectUri) {
        // Redirects must not be followed: the authorization code is read from the redirect itself.
        var httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = restClientBuilder.requestFactory(requestFactory).build();
        this.authenticateUrl = authenticateUrl;
        this.authenticateMethod = HttpMethod.valueOf(authenticateMethod);
        this.authorizeUrl = authorizeUrl;
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
    }

    @Override
    public String authenticate(AuthenticateRequest request) {
        try {
            String sessionCookie = openSession(request);
            String codeVerifier = randomCodeVerifier();
            String code = requestCode(sessionCookie, codeVerifier);
            return requestToken(code, codeVerifier);
        } catch (RestClientResponseException e) {
            log.warn("SSO login failed for user {}", request.username(), e);
            throw new AuthenticationServiceException("SSO answered HTTP " + e.getStatusCode().value()
                    + "; check that client " + clientId + " is not locked and has redirect URI " + redirectUri, e);
        } catch (RestClientException e) {
            log.warn("SSO login failed for user {}", request.username(), e);
            throw new AuthenticationServiceException("SSO is not available", e);
        }
    }

    /** Checks the username and password; returns the SSO session as a {@code Cookie} header value. */
    private String openSession(AuthenticateRequest request) {
        try {
            HttpHeaders headers = restClient.method(authenticateMethod)
                    .uri(authenticateUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity()
                    .getHeaders();
            return headers.getOrDefault(HttpHeaders.SET_COOKIE, List.of()).stream()
                    .map(cookie -> cookie.split(";", 2)[0])
                    .collect(Collectors.joining("; "));
        } catch (HttpClientErrorException.Unauthorized e) {
            @Nullable ErrorResponse error = e.getResponseBodyAs(ErrorResponse.class);
            throw new BadCredentialsException(error == null ? "Invalid credentials" : error.message(), e);
        }
    }

    /** Requests a one-time authorization code for the user of the SSO session. */
    private String requestCode(String sessionCookie, String codeVerifier) {
        URI uri = UriComponentsBuilder.fromUriString(authorizeUrl)
                .queryParam("response_type", "code")
                .queryParam("client_id", "{clientId}")
                .queryParam("redirect_uri", "{redirectUri}")
                // The user's roles are in the token without any scope; openid alone needs no consent page.
                .queryParam("scope", "openid")
                .queryParam("code_challenge", "{codeChallenge}")
                .queryParam("code_challenge_method", "S256")
                .encode()
                .buildAndExpand(clientId, redirectUri, codeChallenge(codeVerifier))
                .toUri();
        @Nullable URI location = restClient.get()
                .uri(uri)
                .header(HttpHeaders.COOKIE, sessionCookie)
                .accept(MediaType.TEXT_HTML)
                .retrieve()
                .toBodilessEntity()
                .getHeaders()
                .getLocation();

        // Only a redirect to our own redirect URI carries a code; any other one leads to a login or consent page.
        if (location == null || !location.toString().startsWith(redirectUri + "?")) {
            throw new AuthenticationServiceException("SSO did not return an authorization code for client " + clientId);
        }
        var params = UriComponentsBuilder.fromUri(location).build().getQueryParams();
        @Nullable String code = params.getFirst("code");
        if (code == null) {
            throw new AuthenticationServiceException("SSO refused the authorization request of client " + clientId
                    + ": " + params.getFirst("error"));
        }
        return URLDecoder.decode(code, StandardCharsets.UTF_8);
    }

    /** Exchanges the authorization code for the user's access token, authenticating as the identity-edge client. */
    private String requestToken(String code, String codeVerifier) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("redirect_uri", redirectUri);
        form.add("code_verifier", codeVerifier);

        @Nullable Map<String, Object> response = restClient.post()
                .uri(tokenUrl)
                // OAuth2 (RFC 6749, 2.3.1) requires the id and secret to be form-encoded before Basic encoding.
                .headers(headers -> headers.setBasicAuth(
                        URLEncoder.encode(clientId, StandardCharsets.UTF_8),
                        URLEncoder.encode(clientSecret, StandardCharsets.UTF_8)))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { });

        if (response == null || !(response.get("access_token") instanceof String token)) {
            throw new AuthenticationServiceException("SSO did not return an access token for client " + clientId);
        }
        return token;
    }

    /** Random PKCE secret that ties the token request to the authorization request (RFC 7636). */
    private static String randomCodeVerifier() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String codeChallenge(String codeVerifier) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
