package com.example.inventoryappmiller.util;

// Result of validating user input. Either valid (with the cleaned values)
// or invalid with a message that explains what to fix.
public final class ValidationResult {

    private final boolean valid;
    private final String errorMessage;
    private final String name;
    private final int quantity;

    private ValidationResult(boolean valid, String errorMessage, String name, int quantity) {
        this.valid = valid;
        this.errorMessage = errorMessage;
        this.name = name;
        this.quantity = quantity;
    }

    public static ValidationResult ok() {
        return new ValidationResult(true, null, null, 0);
    }

    public static ValidationResult okItem(String name, int quantity) {
        return new ValidationResult(true, null, name, quantity);
    }

    public static ValidationResult error(String message) {
        return new ValidationResult(false, message, null, 0);
    }

    public boolean isValid() {
        return valid;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }
}
