package es.uvigo.esei.tfg.catalog.MeasurementUnit;

import java.util.List;

/**
 * DTO representing a measurement unit response.
 */
public class MeasurementUnitResponse {

    private long id;
    private String abbreviation;
    private String type;
    private List<MeasurementUnitTranslationResponse> translations;

    // Constructor needed for JSON serialization
    public MeasurementUnitResponse() {}

    public MeasurementUnitResponse(long id, String abbreviation, String type, List<MeasurementUnitTranslationResponse> translations) {
        this.id           = id;
        this.abbreviation = abbreviation;
        this.type         = type;
        this.translations  = translations;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public List<MeasurementUnitTranslationResponse> getTranslations() { return translations; }
    public void setTranslations(List<MeasurementUnitTranslationResponse> translations) { this.translations = translations; }

}