package com.acme.lms.exam;

import java.util.List;

public record Question(String type, int points, String text, List<String> options, int correctIndex) {
}
