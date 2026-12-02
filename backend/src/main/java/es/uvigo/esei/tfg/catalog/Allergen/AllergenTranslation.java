package es.uvigo.esei.tfg.catalog.Allergen;

import static java.util.Objects.requireNonNull;

public class AllergenTranslation {

    private long allergenId;
    private String locale;
    private String name;

    public AllergenTranslation() {}

    public AllergenTranslation(long allergenId) {
        this.allergenId = allergenId;
    }

    public AllergenTranslation(long allergenId, String locale, String name) {
        this.allergenId = allergenId;
        this.setLocale(locale);
        this.setName(name);
    }

    // Getters and setters

    // Id
    public long getAllergenId() { return allergenId; }
    public void setAllergenId(long allergenId) { this.allergenId = allergenId; }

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
        result = prime * result + Long.hashCode(allergenId);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (!(obj instanceof AllergenTranslation))
            return false;
        AllergenTranslation other = (AllergenTranslation) obj;
        return allergenId == other.allergenId && locale.equals(other.locale);
    }

    @Override
    public String toString() {
        return "AllergenTranslation{allergenId=" + allergenId + ", locale='" + locale + "', name='" + name + "'}";
    }

}