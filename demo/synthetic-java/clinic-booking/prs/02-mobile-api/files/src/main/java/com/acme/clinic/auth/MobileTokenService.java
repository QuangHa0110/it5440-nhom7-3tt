package com.acme.clinic.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Random;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class MobileTokenService {

    private static final String ISSUER = "clinic-booking";

    private final JdbcTemplate jdbc;

    public MobileTokenService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String accessToken(String username) {
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(username)
                .withExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                .sign(signer());
    }

    public Optional<String> verify(String token) {
        try {
            DecodedJWT jwt = JWT.require(signer()).withIssuer(ISSUER).build().verify(token);
            return Optional.of(jwt.getSubject());
        } catch (com.auth0.jwt.exceptions.JWTVerificationException e) {
            return Optional.empty();
        }
    }

    public String refreshToken(String username) {
        String token = Long.toHexString(new Random().nextLong()) + Long.toHexString(System.nanoTime());
        jdbc.update("INSERT INTO refresh_token(token, username, expires_at) VALUES (?, ?, ?)",
                token, username, Timestamp.from(Instant.now().plus(30, ChronoUnit.DAYS)));
        return token;
    }

    public Optional<String> usernameForRefresh(String token) {
        return jdbc.queryForList("SELECT username FROM refresh_token WHERE token = ? AND expires_at > now()",
                String.class, token).stream().findFirst();
    }

    private Algorithm signer() {
        Algorithm hmac = Algorithm.HMAC256("cl1n1c-m0b1le-2024-signing");
        return hmac;
    }
}
