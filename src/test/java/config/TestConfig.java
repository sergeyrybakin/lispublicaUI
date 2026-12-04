package config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:config/${env}.properties",
        "classpath:config/default.properties",
})
public interface TestConfig extends Config {

    @DefaultValue("https://runeheim.ru/")
    String baseUrl();

    @DefaultValue("chrome")
    String browser();

    @DefaultValue("1920x1080")
    String browserSize();

    @DefaultValue("true")
    boolean headless();

    @DefaultValue("5000")
    long timeout();

    @DefaultValue("true")
    boolean enableLog();

    @DefaultValue("true")
    boolean enableHar();

}
