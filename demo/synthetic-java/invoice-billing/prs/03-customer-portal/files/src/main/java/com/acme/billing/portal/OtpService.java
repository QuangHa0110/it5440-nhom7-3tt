package com.acme.billing.portal;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final JdbcTemplate jdbc;
    private final List<String> relays;

    public OtpService(JdbcTemplate jdbc, @Value("${portal.smtp-relays:localhost}") String relays) {
        this.jdbc = jdbc;
        this.relays = Arrays.stream(relays.split(",")).map(String::trim).toList();
    }

    public boolean issue(String email) {
        String code = String.format("%06d", new Random().nextInt(1_000_000));
        int updated = jdbc.update("UPDATE portal_user SET otp_code = ?, otp_expires = ?, otp_attempts = 0 "
                + "WHERE lower(email) = lower(?)", code, Timestamp.from(Instant.now().plus(10, ChronoUnit.MINUTES)),
                email);
        if (updated == 0) {
            return false;
        }
        send(email, code);
        return true;
    }

    public Long verify(String email, String code) {
        List<Long> ids = jdbc.queryForList("SELECT customer_id FROM portal_user WHERE lower(email) = lower(?) "
                + "AND otp_code = ? AND otp_expires > now() AND otp_attempts < 5", Long.class, email, code);
        if (ids.isEmpty()) {
            jdbc.update("UPDATE portal_user SET otp_attempts = otp_attempts + 1 WHERE lower(email) = lower(?)", email);
            return null;
        }
        jdbc.update("UPDATE portal_user SET otp_code = NULL WHERE lower(email) = lower(?)", email);
        return ids.get(0);
    }

    private void send(String email, String code) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(pickRelay());
        sender.setPort(587);
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom("billing-no-reply@acme.example");
        msg.setTo(email);
        msg.setSubject("Mã đăng nhập cổng hóa đơn");
        msg.setText("Mã đăng nhập của bạn là " + code + ". Mã có hiệu lực trong 10 phút.");
        sender.send(msg);
    }

    private String pickRelay() {
        return relays.get(new Random().nextInt(relays.size()));
    }
}
