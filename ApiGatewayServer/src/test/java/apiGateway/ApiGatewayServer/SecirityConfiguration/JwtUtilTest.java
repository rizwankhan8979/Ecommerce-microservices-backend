package apiGateway.ApiGatewayServer.SecirityConfiguration;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    private final String SECRET = java.util.UUID.randomUUID().toString() + java.util.UUID.randomUUID();

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET);
    }

    private String generateTestToken(String subject, String role, long durationMillis) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claims(Map.of("role", role))
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + durationMillis))
                .signWith(key)
                .compact();
    }

    @Test
    void testValidToken_VerificationAndExtraction() {
        String token = generateTestToken("test@example.com", "ROLE_USER", 3600000);

        assertTrue(jwtUtil.validateToken(token));
        assertEquals("test@example.com", jwtUtil.getUserId(token));
        assertEquals("ROLE_USER", jwtUtil.getRole(token));
    }

    @Test
    void testExpiredToken_ValidationFails() {
        String expiredToken = generateTestToken("test@example.com", "ROLE_USER", -3600000);

        assertFalse(jwtUtil.validateToken(expiredToken));
    }

    @Test
    void testInvalidSecretToken_ValidationFails() {
        SecretKey wrongKey = Keys.hmacShaKeyFor("WRONG_SECRET_KEY_12345678901234567890123456789012".getBytes(StandardCharsets.UTF_8));
        String tokenWithWrongKey = Jwts.builder()
                .claims(Map.of("role", "ROLE_USER"))
                .subject("test@example.com")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(wrongKey)
                .compact();

        assertFalse(jwtUtil.validateToken(tokenWithWrongKey));
    }
}
