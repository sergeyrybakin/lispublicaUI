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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.*;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Configuration.timeout;
import static testdata.TestData.*;

@Epic("Autotests.AI")
@Feature("Login")
public class LoginTest extends BaseTest {  // тестовый класс
    // Логин валидной парой
    @Test
    @DisplayName("Логин валидной парой")
    @Description("Логин валидной парой")
    @Story("Логин валидной парой")
    @Severity(SeverityLevel.CRITICAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-001")
    @Tag("smoke")
    void successfulLoginTest() {
        loginPage.openPage();
        HomePage homePage = loginPage.loginAs(USERNAME, PASSWORD);
        homePage.userName().shouldBe(visible, Duration.ofSeconds(timeout)).shouldHave(text(USERNAME));
        homePage.createNewPostButton().shouldBe(visible, Duration.ofSeconds(timeout));
    }

    // Неверный пароль
    @Test
    @DisplayName("Неверный пароль")
    @Description("Неверный пароль")
    @Story("Неверный пароль")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-002")
    @Tag("regress")
    void wrongPasswordTest() {
        loginPage.openPage();
        loginPage.loginExpectingError(USERNAME, WRONG_PASSWORD);
        loginPage.errorMessage().shouldHave(text(DIDNT_FIND_SUCH_PAIR_MESSAGE)); //WRONG_CREDENTIALS_MESSAGE
    }

    // Пароль не заполнен
    @Test
    @DisplayName("Пароль не заполнен")
    @Description("Пароль не заполнен")
    @Story("Пароль не заполнен")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-003")
    @Tag("regress")
    void missingPasswordTest() {
        loginPage.openPage();
        loginPage.loginExpectingError(USERNAME, "");
        loginPage.errorMessage().shouldHave(text(FILL_OUT_FIELD_MESSAGE)); //NO_PASSWORD_MESSAGE
    }

    // Логин не существует
    @Test
    @DisplayName("Логин не существует")
    @Description("Логин не существует")
    @Story("Логин не существует")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-004")
    @Tag("regress")
    void wrongUsernameTest() {
        loginPage.openPage();
        loginPage.loginExpectingError(NO_SUCH_USERNAME, PASSWORD);
        loginPage.errorMessage().shouldHave(text(DIDNT_FIND_SUCH_PAIR_MESSAGE)); //WRONG_CREDENTIALS_MESSAGE
    }

    // Логин не заполнен
    @Test
    @DisplayName("Логин не заполнен")
    @Description("Логин не заполнен")
    @Story("Логин не заполнен")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-005")
    @Tag("regress")
    void emptyUsernameTest() {
        loginPage.openPage();
        loginPage.loginExpectingError("", PASSWORD);
        loginPage.errorMessage().shouldHave(text(FILL_OUT_FIELD_MESSAGE)); //NO_USERNAME_MESSAGE
    }

    // Логин и пароль не заполнены
    @Test
    @DisplayName("Логин и пароль не заполнены")
    @Description("Логин и пароль не заполнены")
    @Story("Логин и пароль не заполнены")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-006")
    @Tag("regress")
    void emptyFormTest() {
        loginPage.openPage();
        loginPage.loginExpectingError("", "");
        loginPage.errorMessage().shouldHave(text(FILL_OUT_FIELD_MESSAGE)); //NO_CREDENTIALS_MESSAGE
    }

    // Логин короче минимума
    @Test
    @DisplayName("Логин короче минимума")
    @Description("Логин короче минимума")
    @Story("Логин короче минимума")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-007")
    @Tag("regress")
    void shortUsernameTest() {
        loginPage.openPage();
        loginPage.loginExpectingError(SHORT_USERNAME, PASSWORD);
        loginPage.errorMessage().shouldHave(text(DIDNT_FIND_SUCH_PAIR_MESSAGE)); //SHORT_USERNAME_MESSAGE
    }

    // Пароль короче минимума
    @Test
    @DisplayName("Пароль короче минимума")
    @Description("Пароль короче минимума")
    @Story("Пароль короче минимума")
    @Severity(SeverityLevel.NORMAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-008")
    @Tag("regress")
    void shortPasswordTest() {
        loginPage.openPage();
        loginPage.loginExpectingError(USERNAME, SHORT_PASSWORD);
        loginPage.errorMessage().shouldHave(text(DIDNT_FIND_SUCH_PAIR_MESSAGE)); //SHORT_PASSWORD_MESSAGE
    }

}
