package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.SsoAuthenticationProvider.AccessToken;
import com.icb.identity_edge.authentication.ui.LoginView;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Every view requires a logged-in user (views are annotated with {@code @PermitAll}); {@link LoginView} at
 * {@code /login} is the only public page; static images under {@code /images/} and the browser-tab icon under {@code /icons/} are public too. The login form is checked by {@link SsoAuthenticationProvider}.
 * The access token it gets is sent with every API call to the authorization server and the gateway.
 */
@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Static images (e.g. the login page background) and the tab icon must load before the user is logged in.
        http.authorizeHttpRequests(authorize -> authorize.requestMatchers("/images/**", "/icons/**").permitAll());
        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> configurer.loginView(LoginView.class));
        return http.build();
    }

    /** Adds the logged-in user's token to the backend API calls of every {@code RestClient}, and to no other URL. */
    @Bean
    RestClientCustomizer accessTokenCustomizer(@Value("${api.authorization-base-url}") String authorizationBaseUrl,
                                               @Value("${api.gateway-base-url}") String gatewayBaseUrl) {
        return builder -> builder.requestInterceptor((request, body, execution) -> {
            String url = request.getURI().toString();
            boolean backendApi = url.startsWith(authorizationBaseUrl + "api/") || url.startsWith(gatewayBaseUrl + "api/");
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (backendApi && authentication != null && authentication.getDetails() instanceof AccessToken token) {
                request.getHeaders().setBearerAuth(token.value());
            }
            return execution.execute(request, body);
        });
    }
}
