package com.eduassess.gateway;

import com.eduassess.gateway.filter.AuthenticationFilter;
import com.eduassess.gateway.util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationFilterTest {

    private final String secret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private AuthenticationFilter filter;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        filter = new AuthenticationFilter(new JwtUtil(secret));
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private String createToken(String email, String role, Long userId, String name) {
        return Jwts.builder()
                .subject(email)
                .claims(Map.of("role", role, "userId", userId, "name", name))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    @Test
    void testMissingTokenReturnsUnauthorized() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/exams").build()
        );
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertFalse(chainCalled.get());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void testPublicEndpointAllowedWithoutToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/exams/published").build()
        );
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(chainCalled.get());
    }

    @Test
    void testStudentBlockedFromAdminEndpoints() {
        String studentToken = createToken("student@eduassess.com", "STUDENT", 2L, "Alice");
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/exams")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + studentToken)
                        .build()
        );
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertFalse(chainCalled.get());
        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
    }

    @Test
    void testAdminAllowedAndHeadersForwarded() {
        String adminToken = createToken("admin@eduassess.com", "ADMIN", 1L, "System Admin");
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/exams")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .build()
        );
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            assertEquals("1", ex.getRequest().getHeaders().getFirst("X-User-Id"));
            assertEquals("admin@eduassess.com", ex.getRequest().getHeaders().getFirst("X-User-Email"));
            assertEquals("ADMIN", ex.getRequest().getHeaders().getFirst("X-User-Role"));
            assertEquals("System Admin", ex.getRequest().getHeaders().getFirst("X-User-Name"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(chainCalled.get());
    }
}
