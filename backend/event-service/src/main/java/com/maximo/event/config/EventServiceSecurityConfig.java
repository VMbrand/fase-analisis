package com.maximo.event.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Local MVP security for the internal event service.
 *
 * Device authentication remains at the AI Gateway boundary. During the local
 * MVP this service is intended to run behind the Docker Compose network, so the
 * gateway can read/write events without Spring's generated browser login.
 */
@Configuration
public class EventServiceSecurityConfig {

    @Bean
    SecurityFilterChain eventServiceSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/events", "/api/v1/events/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/events", "/api/v1/events/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .build();
    }
}
