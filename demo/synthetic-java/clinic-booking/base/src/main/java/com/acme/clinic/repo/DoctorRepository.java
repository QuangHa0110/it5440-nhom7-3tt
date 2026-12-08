package com.acme.clinic.repo;

import com.acme.clinic.model.Doctor;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DoctorRepository {

    public static final String BASE =
            "SELECT d.id, d.full_name, d.specialty, b.name AS branch, d.years_experience "
                    + "FROM doctor d JOIN branch b ON b.id = d.branch_id ";

    public static final RowMapper<Doctor> MAPPER = (rs, i) -> new Doctor(
            rs.getLong("id"), rs.getString("full_name"), rs.getString("specialty"),
            rs.getString("branch"), rs.getInt("years_experience"));

    private final JdbcTemplate jdbc;

    public DoctorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Doctor> findById(long id) {
        return jdbc.query(BASE + "WHERE d.id = ?", MAPPER, id).stream().findFirst();
    }

    public List<Doctor> findBySpecialty(String specialty) {
        return jdbc.query(BASE + "WHERE d.specialty = ? AND d.active ORDER BY d.full_name", MAPPER, specialty);
    }
}
