package ru.protei.data;

import ru.protei.enums.Gender;
import ru.protei.enums.ValidationError;
import java.util.List;
import java.util.stream.Stream;

public class InputsTestData {

    // Негативные тесты
    public static Stream<NegativeFormData> negativeValidationProvider() {
        return Stream.of(
                new NegativeFormData("invalid_email", "Иван", ValidationError.INVALID_EMAIL_FORMAT),
                new NegativeFormData("test@protei.ru", "", ValidationError.EMPTY_NAME),
                new NegativeFormData("test.ru", "", ValidationError.INVALID_EMAIL_FORMAT),
                new NegativeFormData(" @proteitest.ru", "", ValidationError.INVALID_EMAIL_FORMAT)
        );
    }

    // Позитивные тесты
    public static Stream<UserFormData> positiveDataProvider() {
        return Stream.of(
                // Комбинация 1: Мужской, оба чекбокса, радио 2.1 (макс. заполнение + BVA: имя 1 символ)
                new UserFormData("user1@test.com", "А", Gender.MALE, true, true, "2.1"),

                // Комбинация 2: Женский, ни одного чекбокса, радио 2.2 (мин. заполнение)
                new UserFormData("user2@test.com", "Анна-Мария", Gender.FEMALE, false, false, "2.2"),

                // Комбинация 3: Мужской, только первый чекбокс, радио 2.3
                new UserFormData("user3@test.com", "John Doe", Gender.MALE, true, false, "2.3"),

                // Комбинация 4: Женский, только второй чекбокс, радио 2.1
                new UserFormData("user4@test.com", "Имя Очень Длинное", Gender.FEMALE, false, true, "2.1")
        );
    }

    //Переиспользование позитивных данных для теста множественного добавления
    public static List<UserFormData> getMultipleUsers() {
        return positiveDataProvider().limit(2).toList();
    }
}