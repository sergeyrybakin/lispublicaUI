package tests;

import com.codeborne.selenide.Configuration;
import java.util.Map;
import org.openqa.selenium.remote.DesiredCapabilities;
import config.ConfigReader;

public class BrowserDriver {  // настройки драйвера в одном месте — вызов из тестового кода

    public static void configure() {
        Configuration.baseUrl = ConfigReader.testConfig.baseUrl();  // адрес тестируемого приложения
        Configuration.remote = System.getenv().getOrDefault("SELENOID_REMOTE_URL", "https://user1:1234@selenoid.qa.guru/wd/hub");
        Configuration.browser = ConfigReader.testConfig.browser();  // браузер прогона
        Configuration.browserSize = ConfigReader.testConfig.browserSize();  // размер окна
        Configuration.headless = ConfigReader.testConfig.headless();  // без видимого окна
        Configuration.timeout = ConfigReader.testConfig.timeout();  // таймаут ожиданий
        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability("selenoid:options", Map.of(
                "enableLog", ConfigReader.testConfig.enableLog(),
                "enableHAR", ConfigReader.testConfig.enableHar()));  // capabilities сессии фермы
        Configuration.browserCapabilities = caps;  // capabilities сессии фермы
    }
}
