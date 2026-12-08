package com.acme.clinic.model;

import java.time.LocalDateTime;

public record Appointment(long id, long doctorId, long patientId, LocalDateTime slot, String status, String note) {
}
