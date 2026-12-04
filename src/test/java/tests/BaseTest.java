package tests;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import pages.*;

import static com.codeborne.selenide.Selenide.closeWebDriver;  // освободить сессию

public class BaseTest {  // общий lifecycle: setup, ресурсы, teardown

    protected final LoginPage loginPage = new LoginPage();  // page object'ы теста
    protected final RegistrationPage registrationPage = new RegistrationPage();  // page object'ы теста

    @BeforeAll  // setup: конфигурация браузера на класс
    static void beforeAll() {
        BrowserDriver.configure();
        SelenideLogger.addListener("allure", new AllureSelenide());  // скриншот и page source на падении
    }

    @AfterEach  // закрытие сессии после теста
    void afterEach() {
        closeWebDriver();  // освободить сессию
    }
}
