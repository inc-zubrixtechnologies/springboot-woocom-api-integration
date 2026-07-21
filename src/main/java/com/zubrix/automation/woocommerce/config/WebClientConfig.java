package com.zubrix.automation.woocommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${app.perfex.base-url}")
    private String perfexBaseUrl;

    @Value("${app.perfex.auth-token}")
    private String perfexAuthToken;

    @Bean
    public WebClient perfexWebClient() {
        return WebClient.builder()
                .baseUrl(perfexBaseUrl)
                .defaultHeader("authtoken", perfexAuthToken)
                .build();
    }
}