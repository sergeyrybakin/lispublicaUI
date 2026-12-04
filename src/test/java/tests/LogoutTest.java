package tests;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Configuration.timeout;
import static testdata.TestData.PASSWORD;
import static testdata.TestData.USERNAME;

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
import pages.HomePage;

@Epic("Autotests.AI")
@Feature("Logout")
public class LogoutTest extends BaseTest {  // тестовый класс
    // Выход из сессии
    @Test
    @DisplayName("Выход из сессии")
    @Description("Выход из сессии")
    @Story("Выход из сессии")
    @Severity(SeverityLevel.CRITICAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-017")
    @Tag("smoke")
    void successfulLogoutTest() {
        loginPage.openPage();
        HomePage homePage = loginPage.loginAs(USERNAME, PASSWORD);
        homePage.createNewPostButton().shouldBe(visible, Duration.ofSeconds(timeout));
        homePage.logout();
        loginPage.loginForm().shouldBe(visible);
    }
}
