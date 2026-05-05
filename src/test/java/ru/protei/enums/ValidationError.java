package ru.protei.enums;

public enum ValidationError {
    INVALID_EMAIL_FORMAT("Неверный формат E-Mail"),
    INVALID_CREDENTIALS("Неверный E-Mail или пароль"),
    EMPTY_NAME("Поле имя не может быть пустым");

    private final String message;

    ValidationError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public boolean matches(String actualText) {
        return actualText != null && actualText.contains(message);
    }
}