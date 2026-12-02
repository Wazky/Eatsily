package es.uvigo.esei.tfg.catalog.Ingredient;

import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryMapper;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenMapper;

import java.util.List;
import java.util.stream.Collectors;

import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryResponse;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenResponse;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientResponse;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientTranslationResponse;
import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientTranslation;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryTranslation;

/**
 * Static mapper class for converting Ingredient entities to DTOs and vice versa.
 */
import static java.util.Objects.requireNonNull;

public class IngredientMapper {
    
    public IngredientMapper() {}

    public static IngredientResponse toResponse(Ingredient  ingredient) {
        requireNonNull(ingredient, "Ingredient cannot be null");

        IngredientCategoryResponse categoryResponse = IngredientCategoryMapper.toResponse(ingredient.getCategory());

        List<IngredientTranslationResponse> translationResponse = ingredient.getTranslations()
            .stream()
            .map(IngredientMapper::toTranslationResponse)
            .collect(Collectors.toList());

        List<AllergenResponse> allergenResponse = AllergenMapper.toResponseList(ingredient.getAllergens());

        return new IngredientResponse(
            ingredient.getId(),
            categoryResponse,
            translationResponse,
            allergenResponse
        );
    }

    public static List<IngredientResponse> toResponseList(List<Ingredient> ingredients) {
        requireNonNull(ingredients, "Ingredient list cannot be null");

        return ingredients.stream()
            .map(IngredientMapper::toResponse)
            .collect(Collectors.toList());
    }

    public static IngredientTranslationResponse toTranslationResponse(IngredientTranslation translation) {
        requireNonNull(translation, "Ingredient translation cannot be null");
        
        return new IngredientTranslationResponse(
            translation.getLocale(),
            translation.getName()            
        );
    }

}
