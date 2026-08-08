package com.familyfinance.gateway.filter;

import com.familyfinance.common.jwt.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global gateway filter implementing the "Security Flow" diagram:
 * Client -> API Gateway -> JWT Filter -> (valid -> forward | invalid -> 401).
 *
 * Public paths (auth endpoints, swagger, api-docs, actuator) bypass the check.
 * Every other route requires a valid Bearer token; on success the filter
 * forwards the request downstream, additionally propagating the resolved
 * user id / role as headers so backend services need not re-parse the JWT.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/v3/api-docs",
            "/swagger-ui",
            "/webjars",
            "/actuator"
    );

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Browser CORS preflight requests never carry an Authorization header -
        // always let them through so the actual request isn't blocked by a
        // false-negative 401 that the browser then reports as a CORS failure.
        if (request.getMethod() != null && request.getMethod().name().equals("OPTIONS")) {
            return chain.filter(exchange);
        }

        if (isPublic(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing or malformed Authorization header");
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.isTokenValid(token)) {
            return unauthorized(exchange, "Invalid or expired token");
        }

        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Id", String.valueOf(jwtUtil.extractUserId(token)))
                .header("X-User-Email", jwtUtil.extractSubject(token))
                .header("X-User-Role", jwtUtil.extractRole(token))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private boolean isPublic(String path) {
        // NOTE: this must match on a *contains* basis, not just startsWith.
        // The doc-proxy routes rewrite /auth-service/v3/api-docs -> /v3/api-docs
        // downstream, but the JWT filter runs BEFORE that rewrite, so the path
        // it sees is still "/auth-service/v3/api-docs", "/family-service/v3/api-docs",
        // etc. A plain startsWith("/v3/api-docs") never matches those and every
        // service's docs call was being rejected with 401 - breaking the
        // aggregated Swagger UI. Checking "contains" fixes it for every service
        // without having to enumerate each one.
        return PUBLIC_PATHS.stream().anyMatch(path::contains);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        byte[] bytes = ("{\"success\":false,\"message\":\"" + message + "\",\"status\":401}")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
