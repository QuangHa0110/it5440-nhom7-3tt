package com.acme.clinic.model;

public record Doctor(long id, String fullName, String specialty, String branch, int yearsOfExperience) {
}
