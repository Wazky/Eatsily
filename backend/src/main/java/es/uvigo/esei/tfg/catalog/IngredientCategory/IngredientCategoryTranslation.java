package es.uvigo.esei.tfg.catalog.IngredientCategory;

import static java.util.Objects.requireNonNull;

public class IngredientCategoryTranslation {

    private long categoryId;
    private String locale;
    private String name;
    private String description;

    public IngredientCategoryTranslation() {}

    public IngredientCategoryTranslation(long categoryId) {
        this.categoryId = categoryId;
    }

    public IngredientCategoryTranslation(long categoryId, String locale, String name, String description) {
        this.categoryId = categoryId;
        this.setLocale(locale);
        this.setName(name);
        this.setDescription(description);
    }

    // Getters and setters

    // Id
    public long getId() { return categoryId; }
    public void setId(long id) { this.categoryId = id; }

    // Locale
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = requireNonNull(locale, "Locale cannot be null"); }

    // Name
    public String getName() { return name; }
    public void setName(String name) { this.name = requireNonNull(name, "Name cannot be null"); }

    // Description
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // hashCode and equals based on id

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Long.hashCode(categoryId);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (!(obj instanceof IngredientCategoryTranslation))
            return false;
        IngredientCategoryTranslation other = (IngredientCategoryTranslation) obj;
        return categoryId == other.categoryId && locale.equals(other.locale);
    }

    @Override
    public String toString() {
        return "IngredientCategoryTranslation{categoryId=" + categoryId + ", locale='" + locale + "', name='" + name + "', description='" + description + "'}";
    }

}
