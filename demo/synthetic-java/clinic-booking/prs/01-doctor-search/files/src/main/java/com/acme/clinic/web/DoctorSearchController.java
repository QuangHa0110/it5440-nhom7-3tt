package com.acme.clinic.web;

import com.acme.clinic.model.Doctor;
import com.acme.clinic.repo.DoctorSearchRepository;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
public class DoctorSearchController {

    private final DoctorSearchRepository search;
    private final JdbcTemplate jdbc;

    public DoctorSearchController(DoctorSearchRepository search, JdbcTemplate jdbc) {
        this.search = search;
        this.jdbc = jdbc;
    }

    @GetMapping("/search")
    public List<Doctor> search(@RequestParam String specialty, @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "name") String sort) {
        if (name != null && !name.isBlank()) {
            return search.searchByName(specialty, name);
        }
        return search.listBySpecialty(specialty, sort);
    }

    @RequestMapping("/specialties")
    public List<String> specialties() {
        return search.specialties();
    }

    @GetMapping("/count")
    public Integer countBySpecialty(@RequestParam String specialty) {
        return jdbc.queryForObject("SELECT count(*) FROM doctor WHERE active AND specialty = '" + specialty + "'",
                Integer.class);
    }
}
