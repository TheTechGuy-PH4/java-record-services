package com.example;

final class Validation {
    private Validation() {}
    static String text(String value, int maximum, String field) {
        if (value == null || value.isBlank() || value.length() > maximum)
            throw new IllegalArgumentException(field + " must contain 1–" + maximum + " characters and cannot be blank.");
        return value;
    }
    static String phone(String value) {
        if (value == null || !value.matches("[0-9]{10}"))
            throw new IllegalArgumentException("Phone number must contain exactly ten ASCII digits.");
        return value;
    }
}
