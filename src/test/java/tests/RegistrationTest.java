package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Link;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.time.Duration;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.*;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Configuration.timeout;
import static testdata.TestData.*;
import static utils.RandomUtils.getRandomUserName;

@Disabled
@Epic("Autotests.AI")
@Feature("Registration")
public class RegistrationTest extends BaseTest {  // тестовый класс
    // Регистрация нового пользователя
    @Test
    @DisplayName("Регистрация нового пользователя")
    @Description("Регистрация нового пользователя")
    @Story("Регистрация нового пользователя")
    @Severity(SeverityLevel.CRITICAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-009")
    @Tag("smoke")
    void successfulRegistrationTest() {
        String randomUserName = "auto_" + getRandomUserName();

        registrationPage.openPage();
        HomePage homePage = registrationPage.registerAs(randomUserName, PASSWORD, PASSWORD);
        homePage.userName().shouldBe(visible, Duration.ofSeconds(timeout)).shouldHave(text(randomUserName));
        homePage.createNewPostButton().shouldBe(visible, Duration.ofSeconds(timeout));
    }

    // Регистрация существующего логина
    @Test
    @DisplayName("Регистрация существующего логина")
    @Description("Регистрация существующего логина")
    @Story("Регистрация существующего логина")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-010")
    @Tag("regress")
    void duplicateRegistrationTest() {
        String randomUserName = "auto_" + getRandomUserName();

        registrationPage.openPage();
        HomePage homePage = registrationPage.registerAs(randomUserName, PASSWORD, PASSWORD);
        homePage.userName().shouldBe(visible, Duration.ofSeconds(timeout)).shouldHave(text(randomUserName));
        homePage.logout();
        registrationPage.openPage();
        registrationPage.registerExpectingError(randomUserName, PASSWORD, PASSWORD);
        registrationPage.errorMessage().shouldHave(text(USERNAME_TAKEN_MESSAGE));
    }

    // Пароли не совпадают
    @Test
    @DisplayName("Пароли не совпадают")
    @Description("Пароли не совпадают")
    @Story("Пароли не совпадают")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-011")
    @Tag("regress")
    void passwordMismatchTest() {
        String randomUserName = "auto_" + getRandomUserName();

        registrationPage.openPage();
        registrationPage.registerExpectingError(randomUserName, PASSWORD, OTHER_PASSWORD);
        registrationPage.errorMessage().shouldHave(text(PASSWORDS_MISMATCH_MESSAGE));
    }

    // Регистрация без пароля
    @Test
    @DisplayName("Регистрация без пароля")
    @Description("Регистрация без пароля")
    @Story("Регистрация без пароля")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-012")
    @Tag("regress")
    void missingPasswordTest() {
        String randomUserName = "auto_" + getRandomUserName();

        registrationPage.openPage();
        registrationPage.registerExpectingError(randomUserName, "", "");
        registrationPage.errorMessage().shouldHave(text(NO_PASSWORD_MESSAGE));
    }

    // Регистрация без логина
    @Test
    @DisplayName("Регистрация без логина")
    @Description("Регистрация без логина")
    @Story("Регистрация без логина")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-013")
    @Tag("regress")
    void emptyUsernameTest() {
        registrationPage.openPage();
        registrationPage.registerExpectingError("", PASSWORD, PASSWORD);
        registrationPage.errorMessage().shouldHave(text(NO_USERNAME_MESSAGE));
    }

    // Логин короче минимума при регистрации
    @Test
    @DisplayName("Логин короче минимума при регистрации")
    @Description("Логин короче минимума при регистрации")
    @Story("Логин короче минимума при регистрации")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-014")
    @Tag("regress")
    void shortUsernameTest() {
        registrationPage.openPage();
        registrationPage.registerExpectingError(SHORT_USERNAME, PASSWORD, PASSWORD);
        registrationPage.errorMessage().shouldHave(text(SHORT_USERNAME_MESSAGE));
    }

    // Пароль короче минимума при регистрации
    @Test
    @DisplayName("Пароль короче минимума при регистрации")
    @Description("Пароль короче минимума при регистрации")
    @Story("Пароль короче минимума при регистрации")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-015")
    @Tag("regress")
    void shortPasswordTest() {
        String randomUserName = "auto_" + getRandomUserName();

        registrationPage.openPage();
        registrationPage.registerExpectingError(randomUserName, SHORT_PASSWORD, SHORT_PASSWORD);
        registrationPage.errorMessage().shouldHave(text(SHORT_PASSWORD_MESSAGE));
    }

    // Форма регистрации пустая
    @Test
    @DisplayName("Форма регистрации пустая")
    @Description("Форма регистрации пустая")
    @Story("Форма регистрации пустая")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-016")
    @Tag("regress")
    void emptyFormTest() {
        registrationPage.openPage();
        registrationPage.registerExpectingError("", "", "");
        registrationPage.errorMessage().shouldHave(text(NO_CREDENTIALS_MESSAGE));
    }
}
