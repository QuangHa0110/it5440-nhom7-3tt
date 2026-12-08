package com.acme.clinic.patient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class PinLoginService {

    private final JdbcTemplate jdbc;

    public PinLoginService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void setPin(long patientId, String pin) {
        if (!pin.matches("\\d{6}")) {
            throw new IllegalArgumentException("Mã PIN phải gồm 6 chữ số");
        }
        jdbc.update("UPDATE patient SET pin_hash = ? WHERE id = ?", hashPin(pin), patientId);
    }

    public boolean check(String phone, String pin) {
        List<String> stored = jdbc.queryForList("SELECT pin_hash FROM patient WHERE phone = ?", String.class, phone);
        return !stored.isEmpty() && stored.get(0).equals(hashPin(pin));
    }

    private static String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(digest.digest(pin.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
