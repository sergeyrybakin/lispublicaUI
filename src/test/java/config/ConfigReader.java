package config;

import org.aeonbits.owner.ConfigFactory;

public final class ConfigReader {

    static {
        String env = System.getProperty("env", "default");
        if (!"default".equals(env)
                && ConfigReader.class.getClassLoader().getResource("config/" + env + ".properties") == null) {
            throw new IllegalStateException("config/" + env + ".properties not found on classpath");
        }
    }

    private ConfigReader() {
    }

    public static final TestConfig testConfig = ConfigFactory.create(TestConfig.class);
}
