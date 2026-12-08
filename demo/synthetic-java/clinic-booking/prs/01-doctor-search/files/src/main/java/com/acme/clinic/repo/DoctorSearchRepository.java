package com.acme.clinic.repo;

import com.acme.clinic.model.Doctor;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DoctorSearchRepository {

    private static final Map<String, String> SORTS = Map.of(
            "name", "d.full_name",
            "experience", "d.years_experience DESC",
            "branch", "b.name, d.full_name");

    private final JdbcTemplate jdbc;

    public DoctorSearchRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Doctor> searchByName(String specialty, String name) {
        String sql = DoctorRepository.BASE + "WHERE d.specialty = ? AND d.active "
                + "AND unaccent(d.full_name) ILIKE unaccent('%" + name.trim() + "%') ORDER BY d.full_name LIMIT 30";
        return jdbc.query(sql, DoctorRepository.MAPPER, specialty);
    }

    public List<Doctor> listBySpecialty(String specialty, String sort) {
        String column = SORTS.getOrDefault(sort, "d.full_name");
        String orderedSql = DoctorRepository.BASE + "WHERE d.specialty = ? AND d.active ORDER BY " + column;
        return jdbc.query(orderedSql, DoctorRepository.MAPPER, specialty);
    }

    public List<String> specialties() {
        return jdbc.queryForList("SELECT DISTINCT specialty FROM doctor WHERE active ORDER BY specialty", String.class);
    }
}
