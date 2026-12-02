package es.uvigo.esei.tfg.catalog.IngredientCategory;

import java.util.List;

/**
 * DTO representing an ingredient category response.
 */
public class IngredientCategoryResponse {

    private long id;
    private List<IngredientCategoryTranslationResponse> translations;

    // Constructor needed for JSON serialization
    public IngredientCategoryResponse() {}

    public IngredientCategoryResponse(long id, List<IngredientCategoryTranslationResponse> translations) {
        this.id          = id;
        this.translations = translations;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public List<IngredientCategoryTranslationResponse> getTranslations() { return translations; }
    public void setTranslations(List<IngredientCategoryTranslationResponse> translations) { this.translations = translations; }

}