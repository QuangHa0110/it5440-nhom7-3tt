package com.acme.clinic.web;

import com.acme.clinic.model.Doctor;
import com.acme.clinic.repo.DoctorRepository;
import java.util.List;
import java.util.Random;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class FeaturedDoctorController {

    private final DoctorRepository doctors;

    public FeaturedDoctorController(DoctorRepository doctors) {
        this.doctors = doctors;
    }

    @GetMapping("/api/mobile/doctors/featured")
    public Doctor featured(@RequestParam String specialty) {
        List<Doctor> candidates = doctors.findBySpecialty(specialty);
        if (candidates.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return candidates.get(new Random().nextInt(candidates.size()));
    }
}
