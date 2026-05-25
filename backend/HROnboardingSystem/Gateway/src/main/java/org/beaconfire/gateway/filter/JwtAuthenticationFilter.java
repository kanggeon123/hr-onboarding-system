package org.beaconfire.gateway.filter;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.beaconfire.gateway.service.JwtService;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Global JWT authentication filter for Spring Cloud Gateway.
 *
 * <p>Intercepts every incoming request and enforces JWT authentication for all
 * protected routes. Public endpoints (login, register, actuator, etc.) are
 * explicitly whitelisted and bypass validation.
 *
 * <p>On successful validation, the filter adds the following headers so that
 * downstream services can identify the caller without re-parsing the token:
 * <ul>
 *   <li>{@code X-User-Id}    – numeric user ID from token claim</li>
 *   <li>{@code X-User-Name}  – username (JWT subject)</li>
 *   <li>{@code X-User-Email} – e-mail address from token claim</li>
 *   <li>{@code X-User-Roles} – comma-separated role list from token claim</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /**
     * Paths that are accessible without a JWT token.
     * Supports Ant-style wildcards (e.g. {@code /actuator/**}).
     */
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            // Auth endpoints
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/tokens/validate",
            // Actuator / health checks
            "/actuator/**",
            // OpenAPI / Swagger
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/*/v3/api-docs",       // aggregated docs per service
            "/*/swagger-ui/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // ── 1. Allow public paths without any token ──────────────────────────
        if (isPublicPath(path)) {
            log.debug("Skipping JWT validation for public path: {}", path);
            return chain.filter(exchange);
        }

        // ── 2. Require Authorization header ─────────────────────────────────
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or malformed Authorization header for path: {}", path);
            return writeErrorResponse(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "Missing or invalid Authorization header"
            );
        }

        // ── 3. Validate the token ────────────────────────────────────────────
        String token = authHeader.substring(7);
        if (!jwtService.isTokenValid(token)) {
            log.warn("Invalid or expired JWT token for path: {}", path);
            return writeErrorResponse(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
        }

        // ── 4. Propagate user context to downstream services ─────────────────
        Claims claims = jwtService.parseClaims(token);
        ServerHttpRequest enrichedRequest = exchange.getRequest().mutate()
                .header("X-User-Id",    String.valueOf(claims.get("userId")))
                .header("X-User-Name",  claims.getSubject())
                .header("X-User-Email", String.valueOf(claims.get("email")))
                .header("X-User-Roles", String.valueOf(claims.get("roles")))
                .build();

        log.debug("JWT validated for user '{}', forwarding to {}", claims.getSubject(), path);
        return chain.filter(exchange.mutate().request(enrichedRequest).build());
    }

    /** Highest precedence – run before any other gateway filter. */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream()
                .anyMatch(pattern -> PATH_MATCHER.match(pattern, path));
    }

    /**
     * Write a JSON error response and complete the exchange without forwarding.
     */
    private Mono<Void> writeErrorResponse(ServerWebExchange exchange,
                                          HttpStatus status,
                                          String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = String.format(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\"}",
                status.value(), status.getReasonPhrase(), message
        );
        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
