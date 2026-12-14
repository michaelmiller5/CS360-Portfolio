package com.example.inventoryappmiller.util;

import java.util.regex.Pattern;

// Checks all user input before it reaches the data layer. Every rule lives
// here in one place, so the screens never parse or trust raw text themselves.
// No Android dependencies, so every rule is covered by JVM unit tests.
public final class InputValidator {

    public static final int MAX_ITEM_NAME_LENGTH = 50;
    public static final int MAX_QUANTITY = 100_000;
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 30;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 128;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{4,15}$");

    private InputValidator() {
        // Utility class, no instances.
    }

    // Validates a new item's name and quantity text from the Add Item screen.
    public static ValidationResult validateItem(String rawName, String rawQuantity) {
        String name = rawName == null ? "" : rawName.trim();
        String quantityText = rawQuantity == null ? "" : rawQuantity.trim();

        if (name.isEmpty()) {
            return ValidationResult.error("Enter an item name.");
        }
        if (name.length() > MAX_ITEM_NAME_LENGTH) {
            return ValidationResult.error(
                    "Item name must be " + MAX_ITEM_NAME_LENGTH + " characters or fewer.");
        }
        if (quantityText.isEmpty()) {
            return ValidationResult.error("Enter a quantity.");
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            // Covers letters, decimals, and numbers too large for an int.
            return ValidationResult.error("Quantity must be a whole number.");
        }
        if (quantity < 0 || quantity > MAX_QUANTITY) {
            return ValidationResult.error(
                    "Quantity must be between 0 and " + MAX_QUANTITY + ".");
        }
        return ValidationResult.okItem(name, quantity);
    }

    // Validates a username and password when creating a new account.
    public static ValidationResult validateNewAccount(String rawUsername, String password) {
        String username = rawUsername == null ? "" : rawUsername.trim();

        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
            return ValidationResult.error("Username must be " + MIN_USERNAME_LENGTH + " to "
                    + MAX_USERNAME_LENGTH + " characters.");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return ValidationResult.error(
                    "Username can only use letters, numbers, periods, and underscores.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return ValidationResult.error(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return ValidationResult.error(
                    "Password must be " + MAX_PASSWORD_LENGTH + " characters or fewer.");
        }
        return ValidationResult.ok();
    }

    // Login only checks that both fields were filled in. Length rules are not
    // applied here so accounts created before the rules existed can still log in.
    public static ValidationResult validateLogin(String rawUsername, String password) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty() || password == null || password.isEmpty()) {
            return ValidationResult.error("Enter a username and password.");
        }
        return ValidationResult.ok();
    }

    // Validates the phone number that low-stock SMS alerts are sent to.
    public static ValidationResult validatePhoneNumber(String rawNumber) {
        String number = rawNumber == null ? "" : rawNumber.trim().replaceAll("[\\s()-]", "");
        if (!PHONE_PATTERN.matcher(number).matches()) {
            return ValidationResult.error("Enter a valid phone number (digits only).");
        }
        return ValidationResult.ok();
    }

    // Returns the phone number with spaces, dashes, and parentheses removed.
    public static String normalizePhoneNumber(String rawNumber) {
        return rawNumber == null ? "" : rawNumber.trim().replaceAll("[\\s()-]", "");
    }
}
