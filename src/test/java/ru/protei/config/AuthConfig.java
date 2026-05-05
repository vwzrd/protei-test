package ru.protei.config;

import org.aeonbits.owner.Config;

@Config.Sources("classpath:config.properties")
public interface AuthConfig extends Config {

    @Key("valid.email")
    String validEmail();

    @Key("valid.password")
    String validPassword();

    @Key("file.path")
    String filePath();

    @Key("browser")
    @DefaultValue("chrome")
    String browser();

    @Key("headless")
    @DefaultValue("false")
    boolean headless();

    @Key("timeout.default")
    @DefaultValue("5")
    int defaultTimeout();

    @Key("timeout.page.load")
    @DefaultValue("10")
    int pageLoadTimeout();
}