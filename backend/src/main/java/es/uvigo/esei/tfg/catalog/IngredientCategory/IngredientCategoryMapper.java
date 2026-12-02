package es.uvigo.esei.tfg.catalog.IngredientCategory;

import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;

import java.util.List;
import java.util.stream.Collectors;

import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryResponse;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryTranslationResponse;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryTranslation;

import static java.util.Objects.requireNonNull;

/**
 * Mapper for converting IngredientCategory entities to DTOs and vice versa.
 */
public class IngredientCategoryMapper {
    
    public IngredientCategoryMapper() {}

    public static IngredientCategoryResponse toResponse(IngredientCategory category) {
        requireNonNull(category, "Ingredient category cannot be null");

        List<IngredientCategoryTranslationResponse> translationResponse = category.getTranslations()
            .stream()
            .map(IngredientCategoryMapper::toTranslationResponse)
            .collect(Collectors.toList());

            return new IngredientCategoryResponse(
                category.getId(),
                translationResponse
            );
    }

    public static List<IngredientCategoryResponse> toResponseList(List<IngredientCategory> categories) {
        requireNonNull(categories, "Ingredient category list cannot be null");

        return categories.stream()
            .map(IngredientCategoryMapper::toResponse)
            .collect(Collectors.toList());
    }

    private static IngredientCategoryTranslationResponse toTranslationResponse(IngredientCategoryTranslation translation) {
        requireNonNull(translation, "Ingredient category translation cannot be null");
        
        return new IngredientCategoryTranslationResponse(
            translation.getLocale(),
            translation.getName(),
            translation.getDescription()
        );
    }
    
}
