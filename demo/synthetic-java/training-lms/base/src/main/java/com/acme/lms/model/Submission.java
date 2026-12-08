package com.acme.lms.model;

import java.time.Instant;

public record Submission(long id, long courseId, long learnerId, String originalName, String storedName,
        String status, Integer score, Instant submittedAt) {
}
