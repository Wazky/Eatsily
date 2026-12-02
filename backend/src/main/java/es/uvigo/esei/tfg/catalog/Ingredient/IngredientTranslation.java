package es.uvigo.esei.tfg.catalog.Ingredient;

import static java.util.Objects.requireNonNull;

public class IngredientTranslation {
    
    private long ingredientId;
    private String locale;
    private String name;

    public IngredientTranslation() {}

    public IngredientTranslation(long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public IngredientTranslation(long ingredientId, String locale, String name) {
        this.ingredientId = ingredientId;
        this.setLocale(locale);
        this.setName(name);
    }

    // Getters and setters

    // Id
    public long getIngredientId() { return ingredientId; }
    public void setIngredientId(long ingredientId) { this.ingredientId = ingredientId; }

    // Locale
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = requireNonNull(locale, "Locale cannot be null"); }

    // Name
    public String getName() { return name; }
    public void setName(String name) { this.name = requireNonNull(name, "Name cannot be null"); }

    // hashCode and equals based on id

        @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Long.hashCode(ingredientId);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (!(obj instanceof IngredientTranslation))
            return false;
        IngredientTranslation other = (IngredientTranslation) obj;
        return ingredientId == other.ingredientId && locale.equals(other.locale);
    }
    

    @Override
    public String toString() {
        return "IngredientTranslation{ingredientId=" + ingredientId + ", locale='" + locale + "', name='" + name + "'}";
    }

}
