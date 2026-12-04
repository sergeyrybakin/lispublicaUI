package pages;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

public class HomePage extends BasePage {  // Page Object — элементы и действия страницы
    private final SelenideElement layout = $(".sidebar-quick-settings__track");
    private final SelenideElement userName = $(".sidebar-profile-name");
    private final SelenideElement createNewPostButton = $(".header-actions .sidebar-create-btn__label");
    private final SelenideElement logoutButton = $("a[href='https://runeheim.ru/logout']");

    @Step("Открыть страницу /")
    public HomePage openPage() {
        open("/");
        return this;
    }

    public SelenideElement userName() { return userName; }

    public SelenideElement createNewPostButton() {
        return createNewPostButton;
    }

    public SelenideElement layout() {
        return layout;
    }

    @Step("Нажать «Logout»")
    public LoginPage logout() {
        logoutButton.click();
        return new LoginPage();
    }
}
