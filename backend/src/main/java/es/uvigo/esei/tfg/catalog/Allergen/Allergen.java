package es.uvigo.esei.tfg.catalog.Allergen;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * An entity that represents one of the 14 EU-recognized food allergens.
 */
public class Allergen {

    private long id;
    private String code;
    private List<AllergenTranslation> translations = new ArrayList<>();

    // Constructor needed for JSON conversion
    public Allergen() {}

    public Allergen(long id) {
        this.id = id;
    }

    /**
     * Constructs a new instance of {@link Allergen}.
     *
     * @param id identifier of the allergen.
     * @param code fixed code of the allergen (e.g. "GLUTEN"), matched against a static icon asset in the frontend.
     */
    public Allergen(long id, String code) {
        this.id = id;
        this.setCode(code);
    }

    // Getters and setters

    // Id
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    // Code
    public String getCode() { return code; }
    public void setCode(String code) { this.code = requireNonNull(code, "Code cannot be null"); }

    // Translations
    public List<AllergenTranslation> getTranslations() { return translations; }
    public void setTranslations(List<AllergenTranslation> translations) {
        this.translations = requireNonNull(translations, "Translations cannot be null");
    }

    public AllergenTranslation getTranslation(String locale) {
        return translations.stream()
            .filter(t -> t.getLocale().equals(locale))
            .findFirst()
            .orElse(null);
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
        if (!(obj instanceof Allergen))
            return false;
        Allergen other = (Allergen) obj;
        return id == other.id;
    }

    @Override
    public String toString() {
        return "Allergen {id=" + id + ", code=" + code + ", translations=" + translations + "}";
    }

}