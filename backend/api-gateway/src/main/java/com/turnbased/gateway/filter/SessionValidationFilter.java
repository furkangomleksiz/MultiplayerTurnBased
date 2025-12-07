package com.turnbased.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Global filter that validates sessions for all requests except login/register
 * Forwards JSESSIONID cookie to auth-service /auth/me
 * If valid, injects X-User-Id header into downstream request
 */
@Slf4j
@Component
public class SessionValidationFilter implements GlobalFilter, Ordered {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    public SessionValidationFilter(WebClient.Builder webClientBuilder) {
        // Use service discovery - in Docker, use service name directly
        // In local dev, you might need http://localhost:8081
        this.webClient = webClientBuilder.baseUrl("http://auth-service:8081").build();
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        
        // Skip validation for auth endpoints that don't require authentication
        if (path.startsWith("/auth/login") || 
            path.startsWith("/auth/register")) {
            return chain.filter(exchange);
        }
        
        // Extract JSESSIONID cookie
        String sessionId = request.getCookies().getFirst("JSESSIONID") != null 
            ? request.getCookies().getFirst("JSESSIONID").getValue() 
            : null;
        
        if (sessionId == null) {
            return unauthorized(exchange);
        }
        
        // Validate session with auth-service
        return webClient.get()
            .uri("/auth/me")
            .cookie("JSESSIONID", sessionId)
            .retrieve()
            .bodyToMono(Map.class)
            .flatMap(userResponse -> {
                String userId = (String) userResponse.get("id");
                if (userId == null) {
                    return unauthorized(exchange);
                }
                
                // Add X-User-Id header to downstream request
                ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .build();
                
                return chain.filter(exchange.mutate().request(modifiedRequest).build());
            })
            .onErrorResume(e -> {
                log.error("Session validation failed", e);
                return unauthorized(exchange);
            });
    }
    
    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        String body = "{\"error\":\"Unauthorized\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
    
    @Override
    public int getOrder() {
        return -1; // High priority
    }
}

