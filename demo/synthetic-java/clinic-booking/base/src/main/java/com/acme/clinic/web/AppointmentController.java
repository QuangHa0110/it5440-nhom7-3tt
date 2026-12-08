package com.acme.clinic.web;

import com.acme.clinic.model.Appointment;
import com.acme.clinic.repo.AppointmentRepository;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository appointments;
    private final PatientLookup patients;

    public AppointmentController(AppointmentRepository appointments, PatientLookup patients) {
        this.appointments = appointments;
        this.patients = patients;
    }

    @GetMapping
    public List<Appointment> mine(Principal principal) {
        return appointments.findByPatient(patients.idOf(principal));
    }

    @PostMapping
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public void book(Principal principal, @RequestParam long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime slot,
            @RequestParam(required = false) String note) {
        if (!appointments.isSlotFree(doctorId, slot)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Khung giờ đã có người đặt");
        }
        appointments.book(doctorId, patients.idOf(principal), slot, note);
    }

    @DeleteMapping("/{id}")
    public void cancel(Principal principal, @PathVariable long id) {
        if (appointments.cancel(id, patients.idOf(principal)) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
