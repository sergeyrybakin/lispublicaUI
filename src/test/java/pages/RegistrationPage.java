package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class RegistrationPage extends BasePage {  // Page Object — элементы и действия страницы
    private final SelenideElement registerForm = $(".auth-form [data-auth-tab='register']");
    private final SelenideElement loginInput = $("#authRegisterForm [name='login']");
    private final SelenideElement passwordInput = $("#authRegisterForm [name='password']");
    private final SelenideElement confirmPasswordInput = $("#authRegisterForm [name='password_repeat']");
    private final SelenideElement submitButton = $("#authRegisterForm [type='submit']");
    private final SelenideElement errorMessage = el("register-error-message");  // элемент по data-testid

    @Step("Открыть страницу /register")
    public RegistrationPage openPage() {
        open("/"); //open("/register");
        registerForm.click();
        return this;
    }

    @Step("Зарегистрироваться как {userName}")
    public HomePage registerAs(String userName, String password, String confirm) {
        loginInput.setValue(userName);
        passwordInput.setValue(password);
        confirmPasswordInput.setValue(confirm);
        submitButton.click();
        return new HomePage();
    }

    @Step("Зарегистрироваться как {userName}, ожидая ошибку")
    public RegistrationPage registerExpectingError(String userName, String password, String confirm) {
        loginInput.setValue(userName);
        if (!password.isEmpty()) {
            passwordInput.setValue(password);
        }
        if (!confirm.isEmpty()) {
            confirmPasswordInput.setValue(confirm);
        }
        submitButton.click();
        return this;
    }

    public SelenideElement errorMessage() {
        return errorMessage;
    }
}
