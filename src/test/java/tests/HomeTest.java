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
@Feature("Home")
public class HomeTest extends BaseTest {  // тестовый класс
    // Главная после логина — каркас и приветствие
    @Test
    @DisplayName("Главная после логина — каркас и приветствие")
    @Description("Главная после логина — каркас и приветствие")
    @Story("Главная после логина — каркас и приветствие")
    @Severity(SeverityLevel.CRITICAL)
    @Link(url = "https://runeheim.ru/")
    @Issue("ISSUE-018")
    @Tag("smoke")
    void homeLayoutAfterLoginTest() {
        loginPage.openPage();
        HomePage homePage = loginPage.loginAs(USERNAME, PASSWORD);
        homePage.createNewPostButton().shouldBe(visible, Duration.ofSeconds(timeout));
        homePage.layout().shouldBe(visible);
    }
}
