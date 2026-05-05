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
import ru.protei.data.InputsTestData;
import ru.protei.data.NegativeFormData;
import ru.protei.data.UserFormData;
import ru.protei.enums.SuccessMessage;
import ru.protei.enums.ValidationError;
import ru.protei.pages.AuthPage;
import ru.protei.pages.InputsPage;

import java.util.List;

@Epic("Ввод данных")
@Feature("Форма добавления пользователя в таблицу")
public class InputsTest extends BaseTest {

    private InputsPage inputsPage;

    @BeforeEach
    void loginAndNavigate() {
        AuthPage authPage = new AuthPage(getDriver(), CONFIG.defaultTimeout());
        authPage.open(getTestPageUrl())
                .login(CONFIG.validEmail(), CONFIG.validPassword());

        inputsPage = new InputsPage(getDriver(), CONFIG.defaultTimeout());
    }

    // Заполнение всей формы из объекта UserFormData
    private void fillForm(UserFormData user) {
        inputsPage.enterEmail(user.email())
                .enterName(user.name())
                .selectGender(user.gender())
                .setCheckboxes(user.check1(), user.check2())
                .selectRadio(user.radio())
                .clickAdd();
    }

    // Проверка и закрытие модалки успешного добавления
    private void verifyAndCloseSuccessModal() {
        String modalText = inputsPage.getModalText();
        Assertions.assertTrue(SuccessMessage.DATA_ADDED.matches(modalText),
                String.format("Ожидался текст модалки: '%s'. Фактический: '%s'",
                        SuccessMessage.DATA_ADDED.getMessage(), modalText));
        inputsPage.closeModal();
    }

    // ПОЗИТИВНЫЕ ТЕСТЫ

    @ParameterizedTest(name = "Пользователь: {0}")
    @MethodSource("ru.protei.data.InputsTestData#positiveDataProvider")
    @Tag("positive")
    @Story("Успешное добавление данных в таблицу")
    @DisplayName("Позитивные проверки")
    void testPositiveDataSubmission(UserFormData user) {
        fillForm(user);        verifyAndCloseSuccessModal();

        List<String> actualRowData = inputsPage.getLastRowData();
        List<String> expectedRowData = user.toExpectedRow();

        Assertions.assertEquals(expectedRowData, actualRowData,
                String.format("Данные в таблице не совпадают.%nОжидалось: %s%nФактически: %s",
                        expectedRowData, actualRowData));
    }

    @Test
    @Tag("positive")
    @Tag ("smoke")
    @Story("Успешное добавление данных в таблицу")
    @DisplayName("Добавление нескольких записей в таблицу")
    void testMultipleRecordsAddition() {
        List<UserFormData> users = InputsTestData.getMultipleUsers();
        UserFormData firstUser = users.get(0);
        UserFormData secondUser = users.get(1);

        // Добавляем первую запись
        fillForm(firstUser);
        verifyAndCloseSuccessModal();

        // Добавляем вторую запись
        fillForm(secondUser);
        verifyAndCloseSuccessModal();

        // Проверяем состояние таблицы
        Assertions.assertEquals(2, inputsPage.getTableRowCount(),
                "Количество строк в таблице должно быть 2");

        Assertions.assertEquals(firstUser.toExpectedRow(), inputsPage.getRowData(1),
                "Данные первой строки искажены или перезаписаны");

        Assertions.assertEquals(secondUser.toExpectedRow(), inputsPage.getRowData(2),
                "Данные второй строки добавлены некорректно");
    }

    // НЕГАТИВНЫЕ ТЕСТЫ

    @ParameterizedTest(name = "Email: ''{0}'', Имя: ''{1}''")
    @MethodSource("ru.protei.data.InputsTestData#negativeValidationProvider")
    @Tag("negative")
    @Story("Ошибки валидации в полях")
    @DisplayName("Проверка валидации при неверных данных в полях")
    void testNegativeDataValidation(NegativeFormData data) {
        inputsPage.enterEmail(data.email())
                .enterName(data.name())
                .clickAdd();

        String actualError = inputsPage.waitForValidationErrorOrFail();

        Assertions.assertTrue(data.expectedError().matches(actualError),
                String.format("Ожидалась ошибка: '%s'. Фактически: '%s'",
                        data.expectedError().getMessage(), actualError));

        Assertions.assertFalse(inputsPage.isSuccessModalDisplayed(),
                "Ошибка валидации показана, но так же появилось модальное окно успешного добавления данных");
    }

    @Test
    @Tag("negative")
    @Story("Ошибки валидации в полях")
    @DisplayName("Смена текста ошибки при исправлении/поломке полей (в обе стороны)")
    void testErrorMessageSwitching() {
        // Шаг 1: Невалидный email + пустое имя -> ожидаем ошибку email
        inputsPage.enterEmail("invalid_email")
                .enterName("")
                .clickAdd();

        String firstError = inputsPage.getErrorMessage();
        Assertions.assertTrue(ValidationError.INVALID_EMAIL_FORMAT.matches(firstError),
                "Шаг 1: Сначала должна появиться ошибка формата E-Mail. Фактически: " + firstError);

        // Шаг 2: Исправили email -> ожидаем ошибку пустого имени
        inputsPage.enterEmail("valid@protei.ru").clickAdd();

        String secondError = inputsPage.getErrorMessage();
        Assertions.assertTrue(ValidationError.EMPTY_NAME.matches(secondError),
                "Шаг 2: Ошибка не сменилась на ошибку пустого имени! Фактически: " + secondError);
        Assertions.assertFalse(ValidationError.INVALID_EMAIL_FORMAT.matches(secondError),
                "Шаг 2: Старая ошибка E-Mail не удалилась со страницы!");

        // Шаг 3: Сломали email обратно + ввели имя -> ожидаем возврата ошибки email
        inputsPage.enterEmail("invalid_again").enterName("Иван").clickAdd();

        String thirdError = inputsPage.getErrorMessage();
        Assertions.assertTrue(ValidationError.INVALID_EMAIL_FORMAT.matches(thirdError),
                "Шаг 3: Ошибка не вернулась к ошибке E-Mail! Фактически: " + thirdError);
        Assertions.assertFalse(ValidationError.EMPTY_NAME.matches(thirdError),
                "Шаг 3: Старая ошибка пустого имени не удалилась со страницы!");
    }
}
