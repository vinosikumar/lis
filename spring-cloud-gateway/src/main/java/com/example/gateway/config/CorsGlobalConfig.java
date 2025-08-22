package com.example.gateway.config;

import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsGlobalConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(Arrays.asList("http://localhost:4200", "http://194.163.150.172:7080", "https://app-dedalus-10d.inside10d.com", "http://130.78.204.140:9090", "http://130.78.204.112:7791", "http://130.78.204.115:7791", "http://130.78.204.143:9090", "https://dedalus-10d-qa.inside10d.com"));
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        corsConfig.setAllowedHeaders(Arrays.asList("Origin", "Content-Type", "Accept", "Authorization", "X-API-TOKEN"));
        corsConfig.setExposedHeaders(Arrays.asList("Authorization", "X-API-TOKEN"));
        corsConfig.setAllowCredentials(true);
        corsConfig.setMaxAge(3600L);

        source.registerCorsConfiguration("/**", corsConfig);
        return new CorsWebFilter(source);
    }
}
