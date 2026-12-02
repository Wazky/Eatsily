package es.uvigo.esei.tfg.catalog.MeasurementUnit;

import static java.util.Objects.requireNonNull;

public class MeasurementUnitTranslation {
    
    private long unitId;
    private String locale;
    private String name;

    public MeasurementUnitTranslation() {}

    public MeasurementUnitTranslation(long unitId) {
        this.unitId = unitId;
    }

    public MeasurementUnitTranslation(long unitId, String locale, String name) {
        this.unitId = unitId;
        this.setLocale(locale);
        this.setName(name);
    }

    // Getters and setters

    // Id
    public long getId() { return unitId; }
    public void setId(long id) { this.unitId = id; }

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
        result = prime * result + Long.hashCode(unitId);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (!(obj instanceof MeasurementUnitTranslation))
            return false;
        MeasurementUnitTranslation other = (MeasurementUnitTranslation) obj;
        return unitId == other.unitId && locale.equals(other.locale);
    }

    @Override
    public String toString() {
        return "MeasurementUnitTranslation {unitId=" + unitId + ", locale='" + locale + "', name='" + name + "'}";
    }

}
