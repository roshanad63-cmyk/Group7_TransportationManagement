package controller;

import java.util.regex.Pattern;

/**
 * Input rules for the Manage Staff form. Every method returns an error message
 * for the user, or null when the value is fine.
 */
public final class StaffValidator {

    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]*$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{7,15}$");

    public static final int MAX_NAME = 100;
    public static final int MAX_EMAIL = 100;
    public static final int MAX_PHONE = 20;
    public static final int MIN_PASSWORD = 8;

    private StaffValidator() {
    }

    public static String validateName(String name) {
        if (name == null || name.isBlank()) {
            return "Full name is required.";
        }
        name = name.trim();
        if (name.length() < 2) {
            return "Full name must be at least 2 characters.";
        }
        if (name.length() > MAX_NAME) {
            return "Full name must be at most " + MAX_NAME + " characters.";
        }
        if (!NAME.matcher(name).matches()) {
            return "Full name can only contain letters, spaces, dots, hyphens and apostrophes.";
        }
        return null;
    }

    public static String validateEmail(String email) {
        if (email == null || email.isBlank()) {
            return "Email is required.";
        }
        email = email.trim();
        if (email.length() > MAX_EMAIL) {
            return "Email must be at most " + MAX_EMAIL + " characters.";
        }
        if (!EMAIL.matcher(email).matches()) {
            return "Enter a valid email address, for example name@example.com.";
        }
        return null;
    }

    public static String validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return "Phone number is required.";
        }
        String cleaned = cleanPhone(phone);
        if (!PHONE.matcher(cleaned).matches()) {
            return "Enter a valid phone number (7 to 15 digits, optional + at the start).";
        }
        if (cleaned.length() > MAX_PHONE) {
            return "Phone number is too long.";
        }
        return null;
    }

    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "A temporary password is required.";
        }
        if (password.length() < MIN_PASSWORD) {
            return "Temporary password must be at least " + MIN_PASSWORD + " characters.";
        }
        boolean letter = false;
        boolean digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                letter = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            }
        }
        if (!letter || !digit) {
            return "Temporary password must contain at least one letter and one number.";
        }
        return null;
    }

    public static String validateAddress(String address) {
        if (address == null || address.isBlank()) {
            return "Address is required.";
        }
        return address.trim().length() > 255 ? "Address must be at most 255 characters." : null;
    }

    public static String validateLicence(String licence) {
        if (licence == null || licence.isBlank()) {
            return "Licence number is required for drivers.";
        }
        return licence.trim().matches("[A-Za-z0-9 /-]{4,30}") ? null
                : "Licence number must be 4 to 30 letters, numbers, spaces, / or -.";
    }

    /** Removes spaces and dashes so "98-12 345 678" is stored as "9812345678". */
    public static String cleanPhone(String phone) {
        return phone == null ? "" : phone.trim().replaceAll("[\\s\\-()]", "");
    }

    /** Emails are stored trimmed and in lower case so duplicates are caught regardless of case. */
    public static String cleanEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
