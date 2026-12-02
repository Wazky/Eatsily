package es.uvigo.esei.tfg.catalog.Ingredient;

import static java.util.Objects.requireNonNull;

public class IngredientTranslationResponse {
    
    private String locale;
    private String name;

    public IngredientTranslationResponse() {}

    public IngredientTranslationResponse(String locale, String name) {
        this.setLocale(locale);
        this.setName(name);
    }

    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = requireNonNull(locale, "Locale cannot be null"); }

    public String getName() { return name; }
    public void setName(String name) { this.name = requireNonNull(name, "Name cannot be null"); }

}
