package com.finflow.gatewayservice.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    // FIX: include validate endpoint and handle OPTIONS preflight
    private static final List<String> OPEN_PATHS = List.of(
            "/gateway/auth/signup",
            "/gateway/auth/login",
            "/gateway/auth/validate",
            "/v3/api-docs",
            "/swagger-ui.html",
            "/swagger-ui",
            "/swagger-resources",
            "/webjars",
            "/gateway/auth/v3/api-docs",
            "/gateway/applications/v3/api-docs",
            "/gateway/documents/v3/api-docs",
            "/gateway/admin/v3/api-docs"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // FIX: Always let OPTIONS (preflight) through without auth check
        if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        if (OPEN_PATHS.stream().anyMatch(path::startsWith) || 
            path.contains("/v3/api-docs") || 
            path.contains("/swagger-ui") || 
            path.contains("/webjars")) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        String token = extractToken(authHeader);

        log.info("GATEWAY PATH: {}", path);
        log.debug("AUTH HEADER present: {}", authHeader != null);

        if (token == null || !jwtUtil.validateToken(token)) {
            log.error("Invalid or missing JWT token for path: {}", path);
            return onError(exchange, HttpStatus.UNAUTHORIZED);
        }

        String email = jwtUtil.extractEmail(token);
        String role  = jwtUtil.extractRole(token);

        log.info("TOKEN VALID → EMAIL: {}, ROLE: {}", email, role);

        // FIX: Inject X-User-Email and X-User-Role downstream
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Email", email)
                .header("X-User-Role", role)
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private String extractToken(String header) {
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
