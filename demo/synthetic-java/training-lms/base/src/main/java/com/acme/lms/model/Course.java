package com.acme.lms.model;

import java.time.LocalDate;

public record Course(long id, String code, String title, String category, String instructor, int durationHours,
        LocalDate publishedOn) {
}
