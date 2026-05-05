package ru.protei.enums;

public enum SuccessMessage {
    DATA_ADDED("Данные добавлены.");

    private final String message;

    SuccessMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public boolean matches(String actualText) {
        return actualText != null && actualText.contains(message);
    }
}