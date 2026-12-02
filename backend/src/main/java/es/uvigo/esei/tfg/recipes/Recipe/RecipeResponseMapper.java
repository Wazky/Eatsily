package es.uvigo.esei.tfg.recipes.Recipe;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalDateTime;

import es.uvigo.esei.tfg.recipes.Recipe.RecipeDetailResponse;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredientResponse;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepResponse;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeSummaryResponse;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeTranslationResponse;

import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.catalog.Allergen.Allergen;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenResponse;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenMapper;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe.Difficulty;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredient;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStep;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStep.StepType;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepTranslation;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeTranslation;
import es.uvigo.esei.tfg.user.User.User;

import static java.util.Objects.requireNonNull;

public final class RecipeResponseMapper {

    private RecipeResponseMapper() {}

    public static RecipeDetailResponse toRecipeDetailResponse(
        Recipe recipe,
        RecipeTranslation translation,
        List<RecipeIngredient> ingredients,
        List<RecipeStep> steps,
        List<String> availableLocales
    ) {
        final int preparationTime = recipe.getPreparationTime();
        final int cookingTime = recipe.getCookingTime();
        final int waitingTime = recipe.getWaitingTime();

        return new RecipeDetailResponse(
            recipe.getId(),
            new RecipeTranslationResponse(
                translation.getLocale(),
                translation.getTitle(),
                translation.getDescription()
            ),
            availableLocales,
            preparationTime,
            cookingTime,
            waitingTime,
            preparationTime + cookingTime,
            preparationTime + cookingTime + waitingTime,
            recipe.getDifficulty() != null ? recipe.getDifficulty().name() : null,
            recipe.getServings(),
            recipe.isPublic(),
            recipe.isLunchbox(),
            recipe.getImagePath(),
            recipe.getUser().getId(),
            recipe.getUser().getUsername(),
            recipe.getRootRecipeId() != null ? recipe.getRootRecipeId() : 0,
            recipe.getCreatedAt().toLocalDate(),
            recipe.getUpdatedAt() != null ? recipe.getUpdatedAt().toLocalDate() : null,
            toRecipeIngredientResponseList(ingredients),
            toRecipeStepResponseList(steps, translation.getLocale()),
            aggregateAllergenResponses(ingredients)
        );
    }

    public static RecipeSummaryResponse toRecipeSummaryResponse(Recipe recipe, RecipeTranslation translation, List<RecipeIngredient> ingredients) {
        requireNonNull(recipe, "Recipe cannot be null");
        requireNonNull(translation, "RecipeTranslation cannot be null");

        final int preparationTime = recipe.getPreparationTime();
        final int cookingTime = recipe.getCookingTime();
        final int waitingTime = recipe.getWaitingTime();

        return new RecipeSummaryResponse(
            recipe.getId(),
            recipeTranslationTitle(translation),
            recipeTranslationDescription(translation),
            preparationTime,
            cookingTime,
            waitingTime,
            preparationTime + cookingTime,
            preparationTime + cookingTime + waitingTime,
            recipeDifficultyName(recipe.getDifficulty()),
            recipe.getServings(),
            ingredients == null ? 0 : ingredients.size(), // already loaded for the allergens
            recipe.getStepCount(),
            recipe.isPublic(),
            recipe.isLunchbox(),
            recipe.getImagePath(),
            recipeUsername(recipe.getUser()),
            recipeCreatedAt(recipe.getCreatedAt()),
            aggregateAllergenResponses(ingredients)
        );
    }

    /**
     * Aggregates the distinct allergens found across a recipe's ingredients, preserving the
     * order in which they are first encountered.
     *
     * @param ingredients the recipe's ingredients, already hydrated with their {@link Ingredient} (and its allergens). May be {@code null}.
     * @return the distinct allergens found in the ingredients, mapped to {@link AllergenResponse}.
     */
    private static List<AllergenResponse> aggregateAllergenResponses(List<RecipeIngredient> ingredients) {
        if (ingredients == null) return new ArrayList<>();

        final Map<Long, Allergen> uniqueAllergens = new LinkedHashMap<>();
        for (RecipeIngredient recipeIngredient : ingredients) {
            final Ingredient ingredient = recipeIngredient.getIngredient();
            if (ingredient == null || ingredient.getAllergens() == null) continue;

            for (Allergen allergen : ingredient.getAllergens()) {
                uniqueAllergens.putIfAbsent(allergen.getId(), allergen);
            }
        }

        return AllergenMapper.toResponseList(new ArrayList<>(uniqueAllergens.values()));
    }

    public static List<RecipeIngredientResponse> toRecipeIngredientResponseList(List<RecipeIngredient> ingredients) {
        final List<RecipeIngredientResponse> responses = new ArrayList<>();

        for (RecipeIngredient ingredient : ingredients) {
            responses.add(toRecipeIngredientResponse(ingredient));
        }

        return responses;
    }

    public static RecipeIngredientResponse toRecipeIngredientResponse(RecipeIngredient ingredient) {
        return new RecipeIngredientResponse(
                ingredient.getId(),
                ingredient.getIngredient().getId(),                     // Can't be null
                ingredientName(ingredient.getIngredient()),
                categoryName(ingredient.getIngredient().getCategory()), // Can be null
                ingredient.getQuantity(),
                ingredient.getUnit().getId(),                           
                unitName(ingredient.getUnit()),                         
                ingredient.getUnit().getAbbreviation(),
                ingredient.getNotes()
        );
    }

    public static List<RecipeStepResponse> toRecipeStepResponseList(List<RecipeStep> steps, String locale) {
        final List<RecipeStepResponse> responses = new ArrayList<>();

        for (RecipeStep step : steps) {
            responses.add(toRecipeStepResponse(step, locale));
        }

        return responses;
    }

    public static RecipeStepResponse toRecipeStepResponse(RecipeStep step, String locale) {
        final RecipeStepTranslation stepTranslation = step.getTranslation(locale);
        
        return new RecipeStepResponse(
            step.getId(),
            step.getStepNumber(),
            stepTranslationTitle(stepTranslation),
            stepTranslationDescription(stepTranslation),
            step.getDurationMinutes(),
            stepTypeName(step.getStepType()),
            step.getImagePath()
        );
    }

    private static String recipeTranslationTitle(RecipeTranslation translation) {
        return translation != null ? translation.getTitle() : null;
    }

    private static String recipeTranslationDescription(RecipeTranslation translation) {
        return translation != null ? translation.getDescription() : null;
    }

    private static String recipeDifficultyName(Difficulty difficulty) {
        return difficulty != null ? difficulty.name() : null;
    }

    private static String recipeUsername(User user) {
        return user != null ? user.getUsername() : null;
    }

    private static LocalDate recipeCreatedAt(LocalDateTime createdAt) {
        return createdAt != null ? createdAt.toLocalDate() : null;
    }

    private static String ingredientName(Ingredient ingredient) {
        if (ingredient == null || ingredient.getTranslations() == null || ingredient.getTranslations().isEmpty()) return null;
        return ingredient.getTranslations().get(0).getName();
    }    

    private static String categoryName(IngredientCategory category) {
        if (category == null || category.getTranslations() == null || category.getTranslations().isEmpty()) return null;
        return category.getTranslations().get(0).getName();
    }

    private static String unitName(MeasurementUnit unit) {
        if (unit == null || unit.getTranslations() == null || unit.getTranslations().isEmpty()) return null;
        return unit.getTranslations().get(0).getName();
    }

    private static String stepTranslationTitle(RecipeStepTranslation stepTranslation) {
        return stepTranslation != null ? stepTranslation.getTitle() : null;
    }

    private static String stepTranslationDescription(RecipeStepTranslation stepTranslation) {
        return stepTranslation != null ? stepTranslation.getDescription() : null;
    }

    private static String stepTypeName(StepType type) {
        return type != null ? type.name() : null;
    }

}
