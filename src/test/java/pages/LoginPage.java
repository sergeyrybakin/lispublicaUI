package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Configuration.baseUrl;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage extends BasePage {  // Page Object — элементы и действия страницы
    private final SelenideElement loginForm = $("div.auth-form");
    private final SelenideElement loginInput = $("input[placeholder='Логин или email']");
    private final SelenideElement passwordInput = $("input[placeholder='Пароль']");
    private final SelenideElement submitButton = $("#authLoginForm button[type='submit']");
    private final SelenideElement errorMessage = $("#authLoginErrors");

    @Step("Открыть страницу /login")
    public LoginPage openPage() {
        open(baseUrl); //open("/login");
        return this;
    }

    @Step("Войти как {userName}")
    public HomePage loginAs(String userName, String password) {
        loginInput.setValue(userName);
        passwordInput.setValue(password);
        submitButton.click();
        return new HomePage();
    }

    @Step("Войти как {userName}, ожидая ошибку")
    public LoginPage loginExpectingError(String userName, String password) {
        loginInput.setValue(userName);
        if (!password.isEmpty()) {
            passwordInput.setValue(password);
        }
        submitButton.click();
        return this;
    }

    public SelenideElement errorMessage() {
        return errorMessage;
    }

    public SelenideElement loginForm() {
        return loginForm;
    }
}
