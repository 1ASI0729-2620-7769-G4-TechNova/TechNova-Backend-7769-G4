package com.technova.washtrack.shared.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Lets the Angular frontend (another origin) call the API. Origins come from washtrack.cors.allowed-origins.
 * Spring Security picks this source up through {@code http.cors(...)}.
 */
@Configuration
class CorsConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${washtrack.cors.allowed-origins:*}") String[] origins) {
        var cors = new CorsConfiguration();
        cors.setAllowedOriginPatterns(List.of(origins));
        cors.setAllowedMethods(List.of("*"));
        cors.setAllowedHeaders(List.of("*"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }
}
