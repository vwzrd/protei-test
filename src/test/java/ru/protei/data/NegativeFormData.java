package ru.protei.data;

import ru.protei.enums.ValidationError;

public record NegativeFormData(
        String email,
        String name,
        ValidationError expectedError
) {}