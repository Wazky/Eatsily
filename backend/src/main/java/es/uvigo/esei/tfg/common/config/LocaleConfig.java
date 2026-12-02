package es.uvigo.esei.tfg.common.config;

import java.util.Set;
import static java.util.Objects.requireNonNull;

public class LocaleConfig {
    
    private final String defaultLocale;
    private final Set<String> supportedLocales;

    public LocaleConfig(String defaultLocale, Set<String> supportedLocales) {
        this.defaultLocale = requireNonNull(defaultLocale, "Default locale cannot be null");
        this.supportedLocales = requireNonNull(supportedLocales, "Supported locales cannot be null");
    }

    public String getDefaultLocale() { return defaultLocale; }
    public Set<String> getSupportedLocales() { return supportedLocales; }
    public boolean isSupported(String locale) { return supportedLocales.contains(locale); }

}
