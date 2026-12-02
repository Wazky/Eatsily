package es.uvigo.esei.tfg.catalog.Allergen;

import java.util.List;

/**
 * DTO representing an allergen response. The {@code code} field matches a static icon asset
 * in the frontend (e.g. "GLUTEN" -> gluten.svg).
 */
public class AllergenResponse {

    private long id;
    private String code;
    private List<AllergenTranslationResponse> translations;

    // Constructor needed for JSON serialization
    public AllergenResponse() {}

    public AllergenResponse(long id, String code, List<AllergenTranslationResponse> translations) {
        this.id           = id;
        this.code          = code;
        this.translations = translations;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public List<AllergenTranslationResponse> getTranslations() { return translations; }
    public void setTranslations(List<AllergenTranslationResponse> translations) { this.translations = translations; }

}