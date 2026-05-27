package org.beaconfire.gateway.filter;

import io.jsonwebtoken.Claims;
import org.beaconfire.gateway.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link JwtAuthenticationFilter}.
 * <p>
 * Uses Mockito to isolate the filter from {@link JwtService} and
 * Spring's {@link MockServerWebExchange} / {@link MockServerHttpRequest}
 * to build reactive server exchanges without starting a full context.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("JwtAuthenticationFilter")
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @Mock
    private GatewayFilterChain chain;

    @Mock
    private Claims claims;

    @BeforeEach
    void stubChain() {
        // Chain should always return an empty Mono when invoked
        when(chain.filter(any())).thenReturn(Mono.empty());
    }

    // ── getOrder() ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getOrder() returns HIGHEST_PRECEDENCE")
    void getOrder_returnsHighestPrecedence() {
        assertEquals(Ordered.HIGHEST_PRECEDENCE, filter.getOrder());
    }

    // ── Public paths (no JWT required) ────────────────────────────────────────

    @Nested
    @DisplayName("Public paths – JWT validation skipped")
    class PublicPaths {

        private void assertPublicPathSkipsJwt(String path) {
            MockServerHttpRequest request = MockServerHttpRequest.get(path).build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            verify(jwtService, never()).isTokenValid(any());
            verify(chain).filter(exchange);
        }

        @Test
        @DisplayName("/actuator/health is public")
        void actuatorHealth_skipsJwt() {
            assertPublicPathSkipsJwt("/actuator/health");
        }

        @Test
        @DisplayName("/actuator/** wildcard is public")
        void actuatorWildcard_skipsJwt() {
            assertPublicPathSkipsJwt("/actuator/info");
        }

        @Test
        @DisplayName("/swagger-ui/** is public")
        void swaggerUi_skipsJwt() {
            assertPublicPathSkipsJwt("/swagger-ui/index.html");
        }

        @Test
        @DisplayName("/swagger-ui.html is public")
        void swaggerUiHtml_skipsJwt() {
            assertPublicPathSkipsJwt("/swagger-ui.html");
        }

        @Test
        @DisplayName("/v3/api-docs/** is public")
        void v3ApiDocs_skipsJwt() {
            assertPublicPathSkipsJwt("/v3/api-docs/swagger-config");
        }

        @Test
        @DisplayName("/<service>/v3/api-docs aggregated docs path is public")
        void serviceApiDocs_skipsJwt() {
            assertPublicPathSkipsJwt("/application-service/v3/api-docs");
        }
    }

    // ── Authorization header validation ───────────────────────────────────────

    @Nested
    @DisplayName("Authorization header validation")
    class AuthorizationHeader {

        @Test
        @DisplayName("missing Authorization header → 401")
        void missingHeader_returns401() {
            MockServerHttpRequest request =
                    MockServerHttpRequest.get("/api/application/test").build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertAll(
                    () -> assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode()),
                    () -> verify(chain, never()).filter(any())
            );
        }

        @Test
        @DisplayName("Authorization header without 'Bearer ' prefix → 401")
        void basicAuthHeader_returns401() {
            MockServerHttpRequest request = MockServerHttpRequest.get("/api/application/test")
                    .header(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertAll(
                    () -> assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode()),
                    () -> verify(chain, never()).filter(any())
            );
        }

        @Test
        @DisplayName("'Bearer' without space/token → 401")
        void bearerOnly_returns401() {
            MockServerHttpRequest request = MockServerHttpRequest.get("/api/application/test")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertAll(
                    () -> assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode()),
                    () -> verify(chain, never()).filter(any())
            );
        }
    }

    // ── Token validation ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("Token validation")
    class TokenValidation {

        @Test
        @DisplayName("invalid JWT token → 401")
        void invalidToken_returns401() {
            String badToken = "invalid.jwt.token";
            when(jwtService.isTokenValid(badToken)).thenReturn(false);

            MockServerHttpRequest request = MockServerHttpRequest.get("/api/employees/list")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + badToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertAll(
                    () -> assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode()),
                    () -> verify(chain, never()).filter(any())
            );
        }

        @Test
        @DisplayName("expired token → 401")
        void expiredToken_returns401() {
            String expiredToken = "expired.jwt.token";
            when(jwtService.isTokenValid(expiredToken)).thenReturn(false);

            MockServerHttpRequest request = MockServerHttpRequest.get("/api/hr/hiring/applications")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        }

        @Test
        @DisplayName("empty string after 'Bearer ' → 401 (isTokenValid returns false)")
        void emptyToken_returns401() {
            when(jwtService.isTokenValid("")).thenReturn(false);

            MockServerHttpRequest request = MockServerHttpRequest.get("/api/application/test")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer ")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        }
    }

    // ── Valid token – downstream header propagation ───────────────────────────

    @Nested
    @DisplayName("Valid token – user context headers forwarded")
    class ValidToken {

        private static final String VALID_TOKEN = "valid.jwt.token";

        @BeforeEach
        void stubValidToken() {
            when(jwtService.isTokenValid(VALID_TOKEN)).thenReturn(true);
            when(jwtService.parseClaims(VALID_TOKEN)).thenReturn(claims);
            when(claims.get("userId")).thenReturn(42);
            when(claims.getSubject()).thenReturn("john_doe");
            when(claims.get("email")).thenReturn("john@example.com");
            when(claims.get("roles")).thenReturn("ROLE_EMPLOYEE");
        }

        @Test
        @DisplayName("X-User-Id header is set from claims.userId")
        void xUserId_isForwarded() {
            ServerWebExchange captured = runFilterAndCapture("/api/application/onboarding");
            assertEquals("42", captured.getRequest().getHeaders().getFirst("X-User-Id"));
        }

        @Test
        @DisplayName("X-User-Name header is set from claims.subject")
        void xUserName_isForwarded() {
            ServerWebExchange captured = runFilterAndCapture("/api/application/onboarding");
            assertEquals("john_doe", captured.getRequest().getHeaders().getFirst("X-User-Name"));
        }

        @Test
        @DisplayName("X-User-Email header is set from claims.email")
        void xUserEmail_isForwarded() {
            ServerWebExchange captured = runFilterAndCapture("/api/application/onboarding");
            assertEquals("john@example.com", captured.getRequest().getHeaders().getFirst("X-User-Email"));
        }

        @Test
        @DisplayName("X-User-Roles header is set from claims.roles")
        void xUserRoles_isForwarded() {
            ServerWebExchange captured = runFilterAndCapture("/api/application/onboarding");
            assertEquals("ROLE_EMPLOYEE", captured.getRequest().getHeaders().getFirst("X-User-Roles"));
        }

        @Test
        @DisplayName("response status is NOT 401 when token is valid")
        void validToken_doesNotReturn401() {
            MockServerHttpRequest request = MockServerHttpRequest.get("/api/employees/profile")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            filter.filter(exchange, chain).block();

            assertNotEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        }

        /** Helper: run the filter and return the exchange forwarded to the chain. */
        private ServerWebExchange runFilterAndCapture(String path) {
            MockServerHttpRequest request = MockServerHttpRequest.get(path)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            ArgumentCaptor<ServerWebExchange> captor =
                    ArgumentCaptor.forClass(ServerWebExchange.class);

            filter.filter(exchange, chain).block();

            verify(chain, atLeastOnce()).filter(captor.capture());
            return captor.getValue();
        }
    }
}
