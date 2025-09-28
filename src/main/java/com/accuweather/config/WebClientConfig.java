package com.accuweather.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient configuration for API calls
 * Uses Dependency Injection pattern
 */
@Configuration
@RequiredArgsConstructor
public class WebClientConfig {
    
    private final ApiConfig apiConfig;
    
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl(apiConfig.getBaseUrl())
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }
}
