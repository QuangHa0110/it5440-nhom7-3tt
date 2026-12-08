package com.acme.lms.certificate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class PartnerAccountService {

    private final JdbcTemplate jdbc;

    public PartnerAccountService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void register(String login, String password, String organization) {
        jdbc.update("INSERT INTO partner_account(login, password_hash, organization) VALUES (?, ?, ?)", login,
                hash(password), organization);
    }

    public Optional<String> login(String login, String password) {
        List<String> ids = jdbc.queryForList("SELECT login FROM partner_account WHERE login = ? AND password_hash = ?",
                String.class, login, hash(password));
        if (ids.isEmpty()) {
            return Optional.empty();
        }
        String token = UUID.randomUUID().toString();
        jdbc.update("UPDATE partner_account SET remember_token = ? WHERE login = ?", token, login);
        return Optional.of(token);
    }

    static String hash(String password) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA1");
            return HexFormat.of().formatHex(sha.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
