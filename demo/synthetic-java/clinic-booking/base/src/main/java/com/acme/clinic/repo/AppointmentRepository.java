package com.acme.clinic.repo;

import com.acme.clinic.model.Appointment;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AppointmentRepository {

    private static final RowMapper<Appointment> MAPPER = (rs, i) -> new Appointment(
            rs.getLong("id"), rs.getLong("doctor_id"), rs.getLong("patient_id"),
            rs.getTimestamp("slot").toLocalDateTime(), rs.getString("status"), rs.getString("note"));

    private final JdbcTemplate jdbc;

    public AppointmentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Appointment> findByPatient(long patientId) {
        return jdbc.query("SELECT * FROM appointment WHERE patient_id = ? ORDER BY slot DESC", MAPPER, patientId);
    }

    public boolean isSlotFree(long doctorId, LocalDateTime slot) {
        Integer n = jdbc.queryForObject(
                "SELECT count(*) FROM appointment WHERE doctor_id = ? AND slot = ? AND status <> 'CANCELLED'",
                Integer.class, doctorId, Timestamp.valueOf(slot));
        return n != null && n == 0;
    }

    public void book(long doctorId, long patientId, LocalDateTime slot, String note) {
        jdbc.update("INSERT INTO appointment(doctor_id, patient_id, slot, status, note) VALUES (?, ?, ?, 'BOOKED', ?)",
                doctorId, patientId, Timestamp.valueOf(slot), note);
    }

    public int cancel(long id, long patientId) {
        return jdbc.update("UPDATE appointment SET status = 'CANCELLED' WHERE id = ? AND patient_id = ?", id, patientId);
    }
}
