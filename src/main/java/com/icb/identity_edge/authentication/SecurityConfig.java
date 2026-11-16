package com.icb.identity_edge.authentication;

import com.icb.identity_edge.authentication.ui.LoginView;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Every view requires a logged-in user (views are annotated with {@code @PermitAll}); {@link LoginView} at
 * {@code /login} is the only public page; static images under {@code /images/} and the browser-tab icon under {@code /icons/} are public too. The login form is checked by {@link SsoAuthenticationProvider}.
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
}
