package es.uvigo.esei.tfg.common.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import es.uvigo.esei.tfg.common.config.LocaleConfig;

public class AppConfig {

    private static final AppConfig INSTANCE = new AppConfig();

    private final LocaleConfig localeConfig;

    private AppConfig() {
        localeConfig = new LocaleConfig(
            "en", // Default locale
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("en", "es", "gl"))) // Supported locales
        );
    }

    public static AppConfig getInstance() { return INSTANCE; }
    public LocaleConfig getLocaleConfig() { return localeConfig; }

}
