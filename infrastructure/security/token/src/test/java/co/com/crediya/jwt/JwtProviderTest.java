package co.com.crediya.jwt;

import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.*;

class JwtProviderTest {

    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        jwtProvider = new JwtProvider();

        String secret = "miClaveSuperSegura123!@#abcDEF456$%^789ExtraLargaConMuchosChars987654321"; //

        SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        jwtProvider.setSecretKey(secretKey);
        jwtProvider.setExpiration(3600000L);
    }

}
