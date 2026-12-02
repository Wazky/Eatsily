package es.uvigo.esei.tfg.catalog.MeasurementUnit;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * An entity that represents a measurement unit for ingredients in recipes.
 */
public class MeasurementUnit {
    
    public enum UnitType {
        WEIGHT, // g, kg, lb, oz
        VOLUME, // ml, l, cup, tbsp, tsp
        UNIT,   // pcs, slices, pinches, etc.
        OTHER   // Any other type of unit that doesn't fit in the previous categories
    }

    private long id;
    private String abbreviation;
    private UnitType type;
    private List<MeasurementUnitTranslation> translations = new ArrayList<>();


    // Constructor needed for the JSON conversion
    public MeasurementUnit() {}

    public MeasurementUnit(long id) {
        this.id = id;
    }

    public MeasurementUnit(long id, String abbreviation, UnitType type) {
        this.id = id;
        this.setAbbreviation(abbreviation);
        this.setType(type);
    }

    // Getters and Setters

    // Id
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    // Abbreviation
    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = requireNonNull(abbreviation, "Abbreviation cannot be null"); }

    // Unit Type
    public UnitType getType() { return type; }
    public void setType(UnitType type) { this.type = requireNonNull(type, "Type cannot be null"); }

    // Translations
    public List<MeasurementUnitTranslation> getTranslations() { return translations; }
    public void setTranslations(List<MeasurementUnitTranslation> translations) { 
        this.translations = requireNonNull(translations, "Translations cannot be null"); 
    }

    public MeasurementUnitTranslation getTranslation(String locale) {
        return translations.stream()
            .filter(t -> t.getLocale().equals(locale))
            .findFirst()
            .orElse(null);
    }

    public MeasurementUnitTranslation getTranslationWithFallback(String locale) {
        MeasurementUnitTranslation translation = getTranslation(locale);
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
        if (!(obj instanceof MeasurementUnit))
            return false;
        MeasurementUnit other = (MeasurementUnit) obj;
        return id == other.id;
    }

    @Override
    public String toString() {
        return "MeasurementUnit {id=" + id + ", abbreviation='" + abbreviation + "', type=" + type + "}";
    }
}
