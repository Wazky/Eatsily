package es.uvigo.esei.tfg.recipes.RecipeIngredient;

import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredientRequest;
import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredient;

public class RecipeIngredientMapper {

    public RecipeIngredientMapper() {}

    public static RecipeIngredient toEntity(
        RecipeIngredientRequest ingredientRequest,
        Ingredient ingredient,
        MeasurementUnit unit
    ) {
        final RecipeIngredient recipeIngredient = new RecipeIngredient();
        recipeIngredient.setIngredient(ingredient);
        recipeIngredient.setQuantity(ingredientRequest.getQuantity());
        recipeIngredient.setUnit(unit);
        recipeIngredient.setNotes(ingredientRequest.getNotes());

        return recipeIngredient;
    }

}
