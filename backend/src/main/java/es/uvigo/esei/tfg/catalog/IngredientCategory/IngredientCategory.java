package es.uvigo.esei.tfg.catalog.IngredientCategory;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * An entity that represents a category of ingredients.
 */
public class IngredientCategory {
    
    private long id;
    private List<IngredientCategoryTranslation> translations = new ArrayList<>();

    // Constructor needed for JSON conversion    
    public IngredientCategory() {}

    /**
     * Constructs a new instance of {@link IngredientCategory}.
     * 
     * @param id identifier of the ingredient category.
     */
    public IngredientCategory(long id) {
        this.id = id;        
    }
    
    // Getters and setters

    // Id
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    // Translations
    public List<IngredientCategoryTranslation> getTranslations() { return translations; }
    public void setTranslations(List<IngredientCategoryTranslation> translations) { 
        this.translations = requireNonNull(translations, "Translations cannot be null"); 
    }
    
    public IngredientCategoryTranslation getTranslation(String locale) {
        return translations.stream()
            .filter(t -> t.getLocale().equals(locale))
            .findFirst()
            .orElse(null);
    }

    public IngredientCategoryTranslation getTranslationWithFallback(String locale) {
        IngredientCategoryTranslation translation = getTranslation(locale);
        if (translation == null) return translation;

        return translations.isEmpty() ? null : translations.get(0);
    }

    // hashCode and equals based on id

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Long.hashCode(id);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (!(obj instanceof IngredientCategory))
            return false;
        IngredientCategory other = (IngredientCategory) obj;
        return id == other.id;
    }

    @Override
    public String toString() {
        return "IngredientCategory {id=" + id + ", translations=" + translations + "}";
    }

}
