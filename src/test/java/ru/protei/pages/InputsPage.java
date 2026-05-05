package ru.protei.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import ru.protei.enums.Gender;

import java.util.List;
import java.util.stream.Collectors;

public class InputsPage extends BasePage {

    // Форма ввода
    private static final By EMAIL_FIELD = By.id("dataEmail");
    private static final By NAME_FIELD = By.id("dataName");
    private static final By GENDER_SELECT = By.id("dataGender");
    private static final By ADD_BUTTON = By.id("dataSend");

    // Алерт с ошибкой
    private static final By ALERT = By.cssSelector("#dataAlertsHolder .uk-alert");

    // Модалка UIkit
    private static final By MODAL = By.cssSelector(".uk-modal.uk-open");
    private static final By MODAL_CONTENT = By.cssSelector(".uk-modal.uk-open .uk-modal-content");
    private static final By MODAL_OK_BUTTON = By.cssSelector(".uk-modal.uk-open .uk-button");

    // Таблица
    private static final By TABLE_ROWS = By.cssSelector("#dataTable tbody tr");

    public InputsPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    // Динамические локаторы

    private By checkboxBy(String option) {
        return By.id("dataCheck" + option.replace(".", ""));
    }

    private By radioBy(String option) {
        return By.id("dataSelect" + option.replace(".", ""));
    }

    private By rowCellsBy(int rowNumber) {
        return By.cssSelector("#dataTable tbody tr:nth-child(" + rowNumber + ") td");
    }

    // Действия с формой

    @Step("Заполняем E-Mail: {email}")
    public InputsPage enterEmail(String email) {
        fillField(EMAIL_FIELD, email);
        return this;
    }

    @Step("Заполняем Имя: {name}")
    public InputsPage enterName(String name) {
        fillField(NAME_FIELD, name);
        return this;
    }

    @Step("Выбираем пол: {gender}")
    public InputsPage selectGender(Gender gender) {
        new Select(driver.findElement(GENDER_SELECT)).selectByVisibleText(gender.getDisplayName());
        return this;
    }

    @Step("Устанавливаем чекбоксы: 1.1={check1}, 1.2={check2}")
    public InputsPage setCheckboxes(boolean check1, boolean check2) {
        setCheckbox("1.1", check1);
        setCheckbox("1.2", check2);
        return this;
    }

    private void setCheckbox(String option, boolean shouldBeChecked) {
        WebElement checkbox = driver.findElement(checkboxBy(option));
        if (checkbox.isSelected() != shouldBeChecked) {
            checkbox.click();
        }
    }

    @Step("Выбираем радио-кнопку: {radioOption}")
    public InputsPage selectRadio(String radioOption) {
        driver.findElement(radioBy(radioOption)).click();
        return this;
    }

    @Step("Нажимаем кнопку 'Добавить'")
    public InputsPage clickAdd() {
        click(ADD_BUTTON);
        return this;
    }

    // Работа с алертами
    @Step("Получаем текст ошибки валидации")
    public String getErrorMessage() {
        return getTextWhenVisible(ALERT);
    }

    @Step("Ожидаем появления ошибки валидации")
    public String waitForValidationErrorOrFail() {
        try {
            return getErrorMessage();
        } catch (TimeoutException e) {
            if (isSuccessModalDisplayed()) {
                throw new AssertionError(
                        "Форма отправилась с невалидными данными. Появилась модалка успеха.");
            }
            throw new AssertionError(
                    "Интерфейс не отреагировал на ввод невалидных данных (ни ошибки, ни успешного сохранения).");
        }
    }

    // Работа с модалкой

    @Step("Получаем текст из модального окна")
    public String getModalText() {
        return getTextWhenVisible(MODAL_CONTENT);
    }

    @Step("Проверяем, видимо ли модальное окно успешного добавления")
    public boolean isSuccessModalDisplayed() {
        return isElementDisplayed(MODAL);
    }

    @Step("Закрываем модальное окно и ждем его исчезновения")
    public InputsPage closeModal() {
        click(MODAL_OK_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL));
        return this;
    }

    // Работа с таблицей

    @Step("Получаем количество строк в таблице")
    public int getTableRowCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    @Step("Получаем данные из строки под номером {rowNumber}")
    public List<String> getRowData(int rowNumber) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(rowCellsBy(rowNumber)))
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    @Step("Получаем данные из последней добавленной строки")
    public List<String> getLastRowData() {
        return getRowData(getTableRowCount());
    }
}