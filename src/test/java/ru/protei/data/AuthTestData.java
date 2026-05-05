package ru.protei.data;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class AuthTestData {

    //Невалидный формат Email (не проходит регулярку /^[^-]+?@.+?$/)
    public static Stream<Arguments> invalidEmailProvider() {
        return Stream.of(
                Arguments.of("plainaddress", "test"),
                Arguments.of("@missinguser.com", "test"),
                Arguments.of("test@.ru", "test"),
                Arguments.of("", "test"),
                Arguments.of("-@domain.com", "test"),
                Arguments.of(" test@protei.ru", "test")
        );
    }

    //Валидный формат Email, но неверные учетные данные
    public static Stream<Arguments> invalidCredentialsProvider() {
        return Stream.of(
                Arguments.of("wrong@protei.ru", "test"),
                Arguments.of("test@protei.ru", "wrong_pass"),
                Arguments.of("test@protei.ru", "")
        );
    }
}
