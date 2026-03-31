package com.finflow.adminservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${app.service.application-url}")
    private String applicationServiceUrl;

    @Value("${app.service.document-url}")
    private String documentServiceUrl;

    @Value("${app.service.auth-url}")
    private String authServiceUrl;


     //  FIX: @LoadBalanced on WebClient.Builder enables Eureka service-name resolution.
     // The base URLs use plain http:// — Spring Cloud resolves the hostname via Eureka.
    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean("applicationWebClient")
    public WebClient applicationWebClient(WebClient.Builder loadBalancedWebClientBuilder) {
        return loadBalancedWebClientBuilder.baseUrl(applicationServiceUrl).build();
    }

    @Bean("documentWebClient")
    public WebClient documentWebClient(WebClient.Builder loadBalancedWebClientBuilder) {
        return loadBalancedWebClientBuilder.baseUrl(documentServiceUrl).build();
    }

    @Bean("authWebClient")
    public WebClient authWebClient(WebClient.Builder loadBalancedWebClientBuilder) {
        return loadBalancedWebClientBuilder.baseUrl(authServiceUrl).build();
    }
}
