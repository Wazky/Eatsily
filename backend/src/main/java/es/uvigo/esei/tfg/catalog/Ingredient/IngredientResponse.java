package es.uvigo.esei.tfg.catalog.Ingredient;

import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryResponse;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenResponse;

import java.util.List;

/**
 * DTO representing an ingredient response.
 */
public class IngredientResponse {

    private long id;
    private IngredientCategoryResponse category;
    private List<IngredientTranslationResponse> translation;
    private List<AllergenResponse> allergens;

    // Constructor needed for JSON serialization
    public IngredientResponse() {}

    public IngredientResponse(
        long id,
        IngredientCategoryResponse category,
        List<IngredientTranslationResponse> translation,
        List<AllergenResponse> allergens
    ) {
        this.id           = id;
        this.category     = category;
        this.translation  = translation;
        this.allergens    = allergens;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public IngredientCategoryResponse getCategory() { return category; }
    public void setCategory(IngredientCategoryResponse category) { this.category = category; }

    public List<IngredientTranslationResponse> getTranslation() { return translation; }
    public void setTranslation(List<IngredientTranslationResponse> translation) { this.translation = translation; }

    public List<AllergenResponse> getAllergens() { return allergens; }
    public void setAllergens(List<AllergenResponse> allergens) { this.allergens = allergens; }

}
