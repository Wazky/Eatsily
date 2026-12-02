package es.uvigo.esei.tfg.catalog.Ingredient;

import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.Allergen.Allergen;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ingredient {

    private long id;
    private IngredientCategory category;
    private List<IngredientTranslation> translations = new ArrayList<>();
    private List<Allergen> allergens = new ArrayList<>();

    // Constructor needed for JSON conversion
    public Ingredient() {}

    public Ingredient(long id) {
        this.id = id;
    }

    /**
     * Constructs a new instance of {@link Ingredient}.
     * 
     * @param id identifier of the ingredient.
     * @param category category of the ingredient.
     */
    public Ingredient(long id, IngredientCategory category) {
        this.id = id;
        this.setCategory(category);
    }

    // Getters and setters

    // Id
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    // Category
    public IngredientCategory getCategory() { return category; }
    public void setCategory(IngredientCategory category) { this.category = category; }

    // Translations
    public List<IngredientTranslation> getTranslations() { return translations; }
    public void setTranslations(List<IngredientTranslation> translations) { 
        this.translations = requireNonNull(translations, "Translations cannot be null"); 
    }

    public IngredientTranslation getTranslations(String locale) {
        return translations.stream()
            .filter(t -> t.getLocale().equals(locale))
            .findFirst()
            .orElse(null);
    }

    public IngredientTranslation getTranslationWithFallback(String locale) {
        IngredientTranslation translation = getTranslations(locale);
        if (translation == null) return null;

        return translations.isEmpty() ? null : translations.get(0);
    }

    // Allergens
    public List<Allergen> getAllergens() { return allergens; }
    public void setAllergens(List<Allergen> allergens) {
        this.allergens = requireNonNull(allergens, "Allergens cannot be null");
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
        if (!(obj instanceof Ingredient))
            return false;
        Ingredient other = (Ingredient) obj;
        return id == other.id;
    }
    
    // toString method
    @Override
    public String toString() {
        return "Ingredient {id=" + id + ", category=" + category + ", translations=" + translations + "}";
    }
}
