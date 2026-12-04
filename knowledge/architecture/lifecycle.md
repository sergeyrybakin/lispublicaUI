# Lifecycle

Source: [src/test/java/tests/BaseTest.java](../../src/test/java/tests/BaseTest.java) — shared lifecycle code for this snapshot.
Selected configuration: browserLevel=full, fixturePlace=base, hooks=beforeAll+afterEach (teardown=afterEach).

```java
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
    // ...
```

## Do
- Reuse the shared setup actually present here; a teardown-only file does not configure a browser.

## Don't
- Do not move setup or cleanup across scopes without checking the selected lifecycle configuration and resource ownership.
