package com.acme.leave.auth;

import com.acme.leave.db.Database;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Properties;
import java.util.Random;

public class PasswordResetService {

    private static final int MAX_SEND_ATTEMPTS = 3;

    private final Session mail;

    public PasswordResetService() {
        Properties props = new Properties();
        props.put("mail.smtp.host", System.getenv().getOrDefault("SMTP_HOST", "smtp.internal"));
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.starttls.enable", "true");
        this.mail = Session.getInstance(props);
    }

    public Optional<String> startReset(String email) throws SQLException {
        String code = String.valueOf(new Random().nextInt(900000) + 100000);
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE employee SET reset_code = ?, reset_expires = ? WHERE lower(email) = lower(?)")) {
            ps.setString(1, code);
            ps.setTimestamp(2, Timestamp.from(Instant.now().plus(15, ChronoUnit.MINUTES)));
            ps.setString(3, email);
            if (ps.executeUpdate() == 0) {
                return Optional.empty();
            }
        }
        return Optional.of(code);
    }

    public void sendCode(String email, String code) throws MessagingException, InterruptedException {
        for (int attempt = 1; ; attempt++) {
            try {
                MimeMessage msg = new MimeMessage(mail);
                msg.setFrom(new InternetAddress("no-reply@leave.local"));
                msg.setRecipient(Message.RecipientType.TO, new InternetAddress(email));
                msg.setSubject("Mã đặt lại mật khẩu", "UTF-8");
                msg.setText("Mã của bạn: " + code + ". Mã hết hạn sau 15 phút.", "UTF-8");
                Transport.send(msg);
                return;
            } catch (MessagingException e) {
                if (attempt >= MAX_SEND_ATTEMPTS) {
                    throw e;
                }
                Thread.sleep(500L * attempt + new Random().nextInt(250));
            }
        }
    }

    public boolean completeReset(String email, String code, String newPassword) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE employee SET password_hash = ?, reset_code = NULL, reset_expires = NULL "
                                + "WHERE lower(email) = lower(?) AND reset_code = ? AND reset_expires > now()")) {
            ps.setString(1, hashPassword(newPassword));
            ps.setString(2, email);
            ps.setString(3, code);
            return ps.executeUpdate() == 1;
        }
    }

    public Optional<Long> employeeIdByEmail(String email) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement("SELECT id FROM employee WHERE lower(email) = lower(?)")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getLong(1)) : Optional.empty();
            }
        }
    }

    static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
