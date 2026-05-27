package org.beaconfire.gateway.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JwtService}.
 * No Spring context is loaded – all dependencies are wired manually.
 */
@DisplayName("JwtService")
class JwtServiceTest {

    /** Must be ≥ 32 bytes so init() does NOT pad. */
    private static final String SECRET = "test-secret-key-for-jwt-unit-tests!!"; // 37 bytes

    private JwtService jwtService;

    /**
     * The signing key used by our helper {@link #buildToken} to produce
     * tokens that JwtService can verify.  It mirrors what init() builds.
     */
    private Key signingKey;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        jwtService.init();

        // Replicate the key derivation logic so helper tokens are valid
        byte[] keyBytes = SECRET.getBytes(StandardCharsets.UTF_8);
        signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private String buildToken(String subject, long ttlMs, Map<String, Object> extra) {
        return Jwts.builder()
                .setSubject(subject)
                .addClaims(extra)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ttlMs))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    // ── init() ────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("init()")
    class Init {

        @Test
        @DisplayName("short secret (< 32 bytes) is padded and key is created")
        void shortSecret_padsThenInitializesKey() {
            JwtService svc = new JwtService();
            ReflectionTestUtils.setField(svc, "secret", "tiny"); // 4 bytes
            assertDoesNotThrow(svc::init,
                    "init() should not throw even when secret is shorter than 32 bytes");
        }

        @Test
        @DisplayName("secret of exactly 32 bytes is accepted as-is")
        void exactly32Bytes_initializesKey() {
            JwtService svc = new JwtService();
            ReflectionTestUtils.setField(svc, "secret", "exactly-thirty-two-bytes-key!!!!"); // 32 bytes
            assertDoesNotThrow(svc::init);
        }

        @Test
        @DisplayName("secret longer than 32 bytes is accepted as-is")
        void longSecret_initializesKey() {
            JwtService svc = new JwtService();
            ReflectionTestUtils.setField(svc, "secret",
                    "this-secret-is-definitely-longer-than-thirty-two-bytes-for-testing");
            assertDoesNotThrow(svc::init);
        }
    }

    // ── parseClaims() ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("parseClaims()")
    class ParseClaims {

        @Test
        @DisplayName("valid token returns correct subject and custom claims")
        void validToken_returnsAllClaims() {
            Map<String, Object> extra = new HashMap<>();
            extra.put("userId", 42);
            extra.put("email", "alice@example.com");
            extra.put("roles", "ROLE_EMPLOYEE");

            String token = buildToken("alice", 60_000L, extra);
            Claims claims = jwtService.parseClaims(token);

            assertAll(
                    () -> assertEquals("alice", claims.getSubject()),
                    () -> assertEquals(42,   claims.get("userId")),
                    () -> assertEquals("alice@example.com", claims.get("email")),
                    () -> assertEquals("ROLE_EMPLOYEE", claims.get("roles"))
            );
        }

        @Test
        @DisplayName("malformed token string throws exception")
        void malformedToken_throwsException() {
            assertThrows(Exception.class, () -> jwtService.parseClaims("not.a.valid.jwt"));
        }

        @Test
        @DisplayName("token signed with a different key throws exception")
        void wrongSignature_throwsException() {
            Key otherKey = Keys.hmacShaKeyFor(
                    "completely-different-key-that-is-at-least-32-bytes!!"
                            .getBytes(StandardCharsets.UTF_8));

            String tampered = Jwts.builder()
                    .setSubject("hacker")
                    .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
                    .signWith(otherKey, SignatureAlgorithm.HS256)
                    .compact();

            assertThrows(Exception.class, () -> jwtService.parseClaims(tampered));
        }
    }

    // ── isTokenValid() ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("isTokenValid()")
    class IsTokenValid {

        @Test
        @DisplayName("valid, non-expired token returns true")
        void validNonExpiredToken_returnsTrue() {
            assertTrue(jwtService.isTokenValid(buildToken("user", 60_000L, Collections.emptyMap())));
        }

        @Test
        @DisplayName("expired token returns false")
        void expiredToken_returnsFalse() {
            // TTL -1 s → expiration is in the past
            String expired = buildToken("user", -1_000L, Collections.emptyMap());
            assertFalse(jwtService.isTokenValid(expired));
        }

        @Test
        @DisplayName("garbage string returns false without throwing")
        void garbageToken_returnsFalse() {
            assertFalse(jwtService.isTokenValid("garbage.token.string"));
        }

        @Test
        @DisplayName("null token returns false without throwing")
        void nullToken_returnsFalse() {
            assertFalse(jwtService.isTokenValid(null));
        }
    }

    // ── extractUsername() ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("extractUsername()")
    class ExtractUsername {

        @Test
        @DisplayName("returns the subject set in the token")
        void validToken_returnsSubject() {
            String token = buildToken("john_doe", 60_000L, Collections.emptyMap());
            assertEquals("john_doe", jwtService.extractUsername(token));
        }

        @Test
        @DisplayName("works with an email address as subject")
        void emailSubject_returnsEmail() {
            String token = buildToken("hr.manager@company.com", 60_000L, Collections.emptyMap());
            assertEquals("hr.manager@company.com", jwtService.extractUsername(token));
        }
    }
}
