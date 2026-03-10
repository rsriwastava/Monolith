package com.quantlab.core.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    /**
     * Allowed frontend origins
     */
    private static final List<String> ALLOWED_ORIGINS = List.of(
        "https://algo.arihantplus.com",
        "http://localhost:3000",
        "http://localhost:3001"
    );

    /**
     * Explicitly allowed headers - CRITICAL: includes 'clientId' for authentication
     */
    private static final List<String> ALLOWED_HEADERS = List.of(
        "Authorization",
        "Content-Type",
        "Accept",
        "Accept-Language",
        "Cache-Control",
        "X-Requested-With",
        "X-CSRF-Token",
        "X-Api-Version",
        "clientId",      // CRITICAL: Frontend uses this for authentication
        "ClientId",      // Case variation
        "client_id",     // Underscore variation
        "Origin",
        "Referer"
    );

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF if not needed
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Enable CORS with our configuration
                .authorizeHttpRequests(auth -> auth
                    // Allow preflight OPTIONS requests without authentication
                    .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                    .anyRequest().permitAll()
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Set allowed origins
        configuration.setAllowedOrigins(ALLOWED_ORIGINS);
        
        // Set allowed methods
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));
        
        // Explicitly set allowed headers (includes clientId)
        configuration.setAllowedHeaders(ALLOWED_HEADERS);
        
        // Set credentials to false - frontend uses credentials: 'omit'
        configuration.setAllowCredentials(false);
        
        // Expose headers to the frontend
        configuration.setExposedHeaders(List.of("Authorization", "Content-Type", "Set-Cookie"));
        
        // Cache preflight response for 1 hour
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
