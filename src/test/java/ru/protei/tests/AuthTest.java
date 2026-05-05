package ru.protei.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ru.protei.enums.ValidationError;
import ru.protei.pages.AuthPage;

@Epic("Авторизация")
@Feature("Форма входа")
public class AuthTest extends BaseTest {

    private AuthPage authPage;

    @BeforeEach
    void initPage() {
        authPage = new AuthPage(getDriver(), CONFIG.defaultTimeout());
        authPage.open(getTestPageUrl());
    }

    @Test
    @Tag("smoke")
    @Tag("positive")
    @Story("Успешный вход")
    @DisplayName("Авторизация с валидными данными")
    void successLogin() {
        authPage.login(CONFIG.validEmail(), CONFIG.validPassword());

        Assertions.assertTrue(authPage.isDashboardVisible(),
                "Страница ввода данных не открылась после успешного входа");
    }

    @ParameterizedTest(name = "Email: ''{0}'', Pass: ''{1}''")
    @MethodSource("ru.protei.data.AuthTestData#invalidEmailProvider")
    @Tag("negative")
    @Story("Ошибки валидации")
    @DisplayName("Ошибка: Неверный формат E-Mail")
    void testInvalidEmailFormat(String email, String password) {
        authPage.login(email, password);

        String actualError = authPage.getErrorMessage();
        Assertions.assertTrue(ValidationError.INVALID_EMAIL_FORMAT.matches(actualError),
                String.format("Ожидалась ошибка: '%s'. Фактически: '%s'",
                        ValidationError.INVALID_EMAIL_FORMAT.getMessage(), actualError));
    }

    @ParameterizedTest(name = "Email: ''{0}'', Pass: ''{1}''")
    @MethodSource("ru.protei.data.AuthTestData#invalidCredentialsProvider")
    @Tag("negative")
    @Story("Ошибки валидации")
    @DisplayName("Ошибка: Неверный E-Mail или пароль")
    void testInvalidCredentials(String email, String password) {
        authPage.login(email, password);

        String actualError = authPage.getErrorMessage();
        Assertions.assertTrue(ValidationError.INVALID_CREDENTIALS.matches(actualError),
                String.format("Ожидалась ошибка: '%s'. Фактически: '%s'",
                        ValidationError.INVALID_CREDENTIALS.getMessage(), actualError));
    }
}