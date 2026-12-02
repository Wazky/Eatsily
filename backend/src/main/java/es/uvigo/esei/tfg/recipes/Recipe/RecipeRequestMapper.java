package es.uvigo.esei.tfg.recipes.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.uvigo.esei.tfg.recipes.RecipeStep.AddRecipeStepRequest;
import es.uvigo.esei.tfg.recipes.Recipe.AddRecipeTranslationRequest;
import es.uvigo.esei.tfg.recipes.Recipe.CreateRecipeRequest;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepRequest;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepTranslationRequest;
import es.uvigo.esei.tfg.recipes.Recipe.UpdateRecipeTranslationRequest;
import es.uvigo.esei.tfg.recipes.RecipeStep.UpdateRecipeStepTranslationRequest;

import es.uvigo.esei.tfg.user.User.User;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe.Difficulty;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStep;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStep.StepType;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepTranslation;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeTranslation;

import es.uvigo.esei.tfg.common.exceptions.ValidationException;

import es.uvigo.esei.tfg.common.config.AppConfig;
import es.uvigo.esei.tfg.common.config.LocaleUtils;

import static java.util.Objects.requireNonNull;

public final class RecipeRequestMapper {
    
    private RecipeRequestMapper() {}

    public static Recipe toRecipeEntity(CreateRecipeRequest request, User user) 
    throws ValidationException {
        requireNonNull(request, "CreateRecipeRequest cannot be null");

        Recipe recipe = new Recipe();

        recipe.setServings(resolveServings(request));
        recipe.setDifficulty(resolveDifficulty(request));
        recipe.setPublic(request.isPublic());
        recipe.setLunchbox(request.isLunchbox());
        recipe.setImagePath(request.getImagePath());
        recipe.setUser(user);
        recipe.setRootRecipeId(null); 

        return recipe;
    }

    public static RecipeTranslation toRecipeTranslationEntity(CreateRecipeRequest request, Long recipeId, String locale) 
    throws ValidationException {
        requireNonNull(request, "CreateRecipeRequest cannot be null");

        return new RecipeTranslation(
            recipeId,
            locale,
            request.getTitle(),
            request.getDescription()
        );
    }

    public static RecipeTranslation toRecipeTranslationEntity(UpdateRecipeTranslationRequest request,  long recipeId, String locale)
    throws ValidationException {
        requireNonNull(request, "UpdateRecipeTranslationRequest cannot be null");

        return new RecipeTranslation(
            recipeId,
            locale,
            request.getTitle(),
            request.getDescription()
        );
    }

    public static RecipeTranslation toRecipeTranslationEntity(AddRecipeTranslationRequest request, long recipeId, String locale)
    throws ValidationException {
        requireNonNull(request, "AddRecipeTranslationRequest cannot be null");

        return new RecipeTranslation(
            recipeId,
            locale,
            request.getTitle(),
            request.getDescription()
        );
    }

    public static RecipeStep toRecipeStepEntity(RecipeStepRequest stepRequest, String locale) 
    throws ValidationException {
        requireNonNull(stepRequest, "RecipeStepRequest cannot be null");

        final RecipeStep step = new RecipeStep();
        step.setStepNumber(stepRequest.getStepNumber());
        step.setImagePath(stepRequest.getImagePath());
        step.setRecipe(new Recipe(1L)); // Placeholder, overwritten later
        step.setDurationMinutes(stepRequest.getDurationMinutes());
        step.setStepType(resolveStepType(stepRequest.getType()));
        step.setTranslations(
            new ArrayList<>(Collections.singletonList(
                new RecipeStepTranslation(
                    0L, 
                    locale,
                    stepRequest.getTitle(),
                    stepRequest.getDescription()
                )
            ))
        );

        return step;
    }

    public static RecipeStep toRecipeStepEntity(AddRecipeStepRequest stepRequest, long recipeId ,String locale)
    throws ValidationException {
        requireNonNull(stepRequest, "AddRecipeStepRequest cannot be null");

        final RecipeStep step = new RecipeStep();
        step.setStepNumber(stepRequest.getStepNumber());
        step.setImagePath(stepRequest.getImagePath());
        step.setRecipe(new Recipe(recipeId)); // Associate with the correct recipe
        step.setDurationMinutes(stepRequest.getDurationMinutes());
        step.setStepType(resolveStepType(stepRequest.getType()));
        step.setTranslations(
            new ArrayList<>(Collections.singletonList(
                new RecipeStepTranslation(
                    0L, 
                    locale,
                    stepRequest.getTitle(),
                    stepRequest.getDescription()
                )
            ))
        );

        return step;
    }

    public static List<RecipeStep> toRecipeStepEntityList(List<RecipeStepRequest> stepRequests, String locale)
    throws ValidationException {
        requireNonNull(stepRequests, "Step requests list cannot be null");

        List<RecipeStep> steps = new ArrayList<>();
        for (RecipeStepRequest stepRequest : stepRequests) {
            steps.add(toRecipeStepEntity(stepRequest, locale));
        }
        return steps;
    }

    public static List<RecipeStepTranslation> toRecipeStepTranslationEntityList(List<RecipeStepTranslationRequest> stepTranslationRequest, String locale)
    throws ValidationException {
        requireNonNull(stepTranslationRequest, "Step translation requests list cannot be null");

        List<RecipeStepTranslation> stepTranslations = new ArrayList<>();
        for (RecipeStepTranslationRequest stepRequest : stepTranslationRequest) {
            stepTranslations.add(toRecipeStepTranslationEntity(stepRequest, locale));
        }
        return stepTranslations;
    }

    
    public static RecipeStepTranslation toRecipeStepTranslationEntity(RecipeStepTranslationRequest stepRequest, String locale)
    throws ValidationException {
        requireNonNull(stepRequest, "RecipeStepTranslationRequest cannot be null");

        return new RecipeStepTranslation(
            stepRequest.getStepId(),
            locale,
            stepRequest.getTitle(),
            stepRequest.getDescription()
        );
    }

    public static RecipeStepTranslation toRecipeStepTranslationEntity(UpdateRecipeStepTranslationRequest stepRequest, Long stepId, String locale)
    throws ValidationException {
        requireNonNull(stepRequest, "UpdateRecipeStepTranslationRequest cannot be null");

        return new RecipeStepTranslation(
            stepId,
            locale,
            stepRequest.getTitle(),
            stepRequest.getDescription()
        );
    }

    private static StepType resolveStepType(String type)
    throws ValidationException {
        if (type == null || type.trim().isEmpty()) return StepType.PREPARATION; // Default to PREPARATION if not provided

        try {
            return StepType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid step type value: " + type);
        }
    }

    private static int resolveServings(CreateRecipeRequest request) {
        return request.getServings() != null
            ? request.getServings()
            : 0; // Default to 0 if not provided, or throw an exception if it's mandatory
    }

    private static Difficulty resolveDifficulty(CreateRecipeRequest request)
    throws ValidationException {
        String difficulty = request.getDifficulty();
        if (difficulty == null || difficulty.trim().isEmpty() || difficulty.trim().equalsIgnoreCase("none")) {
            return null;
        }

        try {
            return Difficulty.valueOf(difficulty.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid difficulty value: " + difficulty);
        }
    }

}
