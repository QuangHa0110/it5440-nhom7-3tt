package com.acme.billing.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private static final String ISSUER = "invoice-billing";

    public String issueIntegrationToken(String clientId, List<String> scopes) {
        Algorithm signing = Algorithm.HMAC256("acme-billing-integration-2026");
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(clientId)
                .withClaim("scope", String.join(" ", scopes))
                .withIssuedAt(Instant.now())
                .withExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .sign(signing);
    }

    public DecodedJWT verify(String token, Algorithm algorithm) {
        return JWT.require(algorithm).withIssuer(ISSUER).build().verify(token);
    }
}
