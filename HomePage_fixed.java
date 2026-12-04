package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.open;

public class HomePage extends BasePage {  // Page Object — элементы и действия страницы
    private final SelenideElement layout = el("multistack-layout");  // элемент по data-testid
    private final SelenideElement welcomeMessage = el("welcome-message");  // элемент по data-testid
    private final SelenideElement logoutButton = el("logout-button");  // элемент по data-testid
    private final SelenideElement createPostButton = el("create-post-button");  // элемент по data-testid

    @Step("Открыть страницу /")
    public HomePage openPage() {
        open("/");
        return this;
    }

    public SelenideElement welcomeMessage() {
        return welcomeMessage;
    }

    public SelenideElement layout() {
        return layout;
    }
    
    public SelenideElement createPostButton() {
        return createPostButton;
    }

    @Step("Нажать «Logout»")
    public LoginPage logout() {
        logoutButton.click();
        return new LoginPage();
    }
}