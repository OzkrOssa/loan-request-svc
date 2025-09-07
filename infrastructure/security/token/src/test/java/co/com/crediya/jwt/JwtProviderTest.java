package co.com.crediya.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import static org.assertj.core.api.Assertions.assertThat;

class JwtProviderTest {

    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        jwtProvider = new JwtProvider();
        jwtProvider.setSecret("my-super-secret-key-my-super-secret-key"); // mínimo 32 bytes
        jwtProvider.setExpiration(3600); // 1 hora
        jwtProvider.init();
    }

    private String generateToken(String email, String role) {
        SecretKey key = jwtProvider.getSecretKey();
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @Test
    void givenValidToken_whenValidate_thenReturnTrue() {
        String token = generateToken("user@test.com", "USER");

        boolean isValid = jwtProvider.validateToken(token);

        assertThat(isValid).isTrue();
    }

    @Test
    void givenInvalidToken_whenValidate_thenReturnFalse() {
        String invalidToken = "this.is.not.a.jwt";

        boolean isValid = jwtProvider.validateToken(invalidToken);

        assertThat(isValid).isFalse();
    }

    @Test
    void givenValidToken_whenGetEmailFromToken_thenReturnSubject() {
        String token = generateToken("user@test.com", "USER");

        String email = jwtProvider.getEmailFromToken(token);

        assertThat(email).isEqualTo("user@test.com");
    }

    @Test
    void givenValidToken_whenGetRoleFromToken_thenReturnRole() {
        String token = generateToken("user@test.com", "ADMIN");

        String role = jwtProvider.getRoleFromToken(token);

        assertThat(role).isEqualTo("ADMIN");
    }
}
