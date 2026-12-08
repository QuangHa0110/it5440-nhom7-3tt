package com.acme.clinic.notify;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Reminder implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String phone;
    private final String patientName;
    private final String doctorName;
    private final LocalDateTime slot;

    public Reminder(String phone, String patientName, String doctorName, LocalDateTime slot) {
        this.phone = phone;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.slot = slot;
    }

    public String phone() { return phone; }
    public String patientName() { return patientName; }
    public String doctorName() { return doctorName; }
    public LocalDateTime slot() { return slot; }
}
