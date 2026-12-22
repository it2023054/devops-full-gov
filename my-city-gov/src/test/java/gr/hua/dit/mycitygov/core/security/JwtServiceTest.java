package gr.hua.dit.mycitygov.core.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

class JwtServiceTest {

    // At least 32 bytes are required for HS256. Test-only value, not a real secret.
    private static final String SECRET = "test-secret-test-secret-test-secret-123";

    private JwtService service(String secret, String issuer, String audience, long ttlMinutes) {
        return new JwtService(secret, issuer, audience, ttlMinutes);
    }

    @Test
    void issuedTokenCanBeParsed() {
        JwtService jwt = service(SECRET, "issuer", "audience", 60L);

        String token = jwt.issue("client01", List.of("ROLE_A", "ROLE_B"));
        Claims claims = jwt.parse(token);

        assertEquals("client01", claims.getSubject());
        assertEquals("issuer", claims.getIssuer());
        assertEquals(List.of("ROLE_A", "ROLE_B"), claims.get("roles", List.class));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwt = service(SECRET, "issuer", "audience", 60L);
        String token = jwt.issue("client01", List.of("ROLE_A"));

        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JwtException.class, () -> jwt.parse(tampered));
    }

    @Test
    void tokenSignedWithDifferentSecretIsRejected() {
        JwtService issuer = service(SECRET, "issuer", "audience", 60L);
        JwtService other = service("another-secret-another-secret-another-1234", "issuer", "audience", 60L);

        String token = issuer.issue("client01", List.of());

        assertThrows(JwtException.class, () -> other.parse(token));
    }

    @Test
    void tokenWithWrongIssuerIsRejected() {
        JwtService issuer = service(SECRET, "issuer-a", "audience", 60L);
        JwtService verifier = service(SECRET, "issuer-b", "audience", 60L);

        String token = issuer.issue("client01", List.of());

        assertThrows(JwtException.class, () -> verifier.parse(token));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwt = service(SECRET, "issuer", "audience", -1L);

        String token = jwt.issue("client01", List.of());

        assertThrows(JwtException.class, () -> jwt.parse(token));
    }
}
