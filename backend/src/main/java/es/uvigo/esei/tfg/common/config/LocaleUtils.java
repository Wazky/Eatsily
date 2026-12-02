package es.uvigo.esei.tfg.common.config;

public final class LocaleUtils {
    
    private LocaleUtils() {}

    public static String resolve(String locale, LocaleConfig config) {
        if (locale == null || locale.trim().isEmpty()) {
            return config.getDefaultLocale();
        }

        String trimmedLocale = locale.trim();

        return config.isSupported(trimmedLocale) ? trimmedLocale : config.getDefaultLocale();
    }
    
}
