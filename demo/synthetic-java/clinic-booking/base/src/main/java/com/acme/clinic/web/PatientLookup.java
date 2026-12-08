package com.acme.clinic.web;

import java.security.Principal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PatientLookup {

    private final JdbcTemplate jdbc;

    public PatientLookup(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long idOf(Principal principal) {
        Long id = jdbc.queryForObject("SELECT id FROM patient WHERE username = ?", Long.class, principal.getName());
        if (id == null) {
            throw new IllegalStateException("Tài khoản chưa gắn hồ sơ bệnh nhân");
        }
        return id;
    }
}
