package com.unsia.pawmood.util;

/**
 * Validasi pure-Java untuk input form catatan perawatan anabul.
 */
public class CareLogValidator {

    public boolean isValidCatName(String name) {
        return name != null && name.trim().length() >= 2;
    }

    public boolean isValidDate(String date) {
        return date != null && date.trim().matches("^\\d{2}/\\d{2}/\\d{4}$");
    }

    public boolean isValidAgeInput(String ageText) {
        if (ageText == null || ageText.trim().isEmpty()) return false;
        try {
            double val = Double.parseDouble(ageText.trim());
            return val >= 0.0 && val <= 30.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
