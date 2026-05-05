package ru.protei.tests;

import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.protei.config.AuthConfig;
import ru.protei.extensions.ScreenshotExtension;
import ru.protei.factory.WebDriverFactory;

import java.io.File;

public abstract class BaseTest {
    protected static final Logger log = LoggerFactory.getLogger(BaseTest.class);
    protected static final AuthConfig CONFIG = ConfigFactory.create(AuthConfig.class);

    protected WebDriver driver;

    @RegisterExtension
    final ScreenshotExtension screenshotExtension = new ScreenshotExtension(() -> this.driver);

    @BeforeEach
    public void setUp() {
        driver = WebDriverFactory.create(CONFIG.browser(), CONFIG.headless());
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }

    protected String getTestPageUrl() {
        return "file:///" + new File(CONFIG.filePath()).getAbsolutePath();
    }
}