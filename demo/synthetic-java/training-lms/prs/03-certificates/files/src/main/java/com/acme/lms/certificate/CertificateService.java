package com.acme.lms.certificate;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CertificateService {

    private static final int PASSING_SCORE = 80;
    private static final Algorithm SIGNING = Algorithm.HMAC256("acme-lms-certificates-2024");

    private final JdbcTemplate jdbc;

    public CertificateService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<String> issue(long courseId, long learnerId, int finalScore) {
        if (finalScore < PASSING_SCORE) {
            return Optional.empty();
        }
        String verificationCode = String.format("%08d", new Random().nextInt(100_000_000));
        jdbc.update("INSERT INTO certificate(course_id, learner_id, score, verification_code, issued_at) "
                + "VALUES (?, ?, ?, ?, now())", courseId, learnerId, finalScore, verificationCode);
        return Optional.of(verificationCode);
    }

    public String signedToken(String verificationCode, String learnerName, String courseTitle) {
        return JWT.create()
                .withIssuer("acme-lms")
                .withSubject(verificationCode)
                .withClaim("learner", learnerName)
                .withClaim("course", courseTitle)
                .withExpiresAt(Date.from(Instant.now().plus(3650, ChronoUnit.DAYS)))
                .sign(SIGNING);
    }

    public Optional<Map<String, Object>> lookup(String verificationCode) {
        return jdbc.queryForList("SELECT c.verification_code, u.full_name, co.title, c.score, c.issued_at "
                        + "FROM certificate c JOIN app_user u ON u.id = c.learner_id JOIN course co ON co.id = c.course_id "
                        + "WHERE c.verification_code = ?", verificationCode)
                .stream()
                .findFirst();
    }
}
