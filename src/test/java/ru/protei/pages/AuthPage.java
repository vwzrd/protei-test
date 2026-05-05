package ru.protei.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AuthPage extends BasePage {

    private static final By EMAIL_FIELD = By.id("loginEmail");
    private static final By PASSWORD_FIELD = By.id("loginPassword");
    private static final By LOGIN_BUTTON = By.id("authButton");
    private static final By ALERT = By.cssSelector("#authAlertsHolder .uk-alert");
    private static final By INPUTS_PAGE = By.id("inputsPage");

    public AuthPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    @Step("Открытие страницы: {url}")
    public AuthPage open(String url) {
        driver.get(url);
        return this;
    }

    @Step("Авторизация: email={email}, password={password}")
    public AuthPage login(String email, String password) {
        fillField(EMAIL_FIELD, email);
        fillField(PASSWORD_FIELD, password);
        click(LOGIN_BUTTON);
        return this;
    }

    @Step("Получаем текст ошибки")
    public String getErrorMessage() {
        return getTextWhenVisible(ALERT);
    }

    @Step("Проверяем, открылась ли форма ввода данных")
    public boolean isDashboardVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(INPUTS_PAGE)).isDisplayed();
    }
}