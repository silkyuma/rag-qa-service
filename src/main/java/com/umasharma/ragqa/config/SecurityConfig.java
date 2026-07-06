package com.umasharma.ragqa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Two security postures, selected by Spring profile:
 * <p>
 * - "local"/"dev": everything is open. This exists so anyone cloning the repo
 *   can run and demo the API in minutes without standing up an identity
 *   provider first.
 * <p>
 * - default/"prod": a real OAuth2 Resource Server. Point
 *   {@code spring.security.oauth2.resourceserver.jwt.issuer-uri} at any
 *   OpenID Connect provider (Keycloak, Auth0, Azure AD / Entra ID, Okta...)
 *   and every request to /api/** must carry a valid Bearer JWT.
 */
@Configuration
public class SecurityConfig {

    @Bean
    @Profile({"local", "dev"})
    public SecurityFilterChain openFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    @Profile("!local & !dev")
    public SecurityFilterChain jwtFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/actuator/health").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(OAuth2ResourceServerConfigurer::jwt);
        return http.build();
    }
}
