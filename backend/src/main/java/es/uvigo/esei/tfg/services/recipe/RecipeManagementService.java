package es.uvigo.esei.tfg.services.recipe;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Logger;

// DAOs
import es.uvigo.esei.tfg.dao.user.UsersDAO;
// DTOs
import es.uvigo.esei.tfg.dto.recipe.requests.AddRecipeStepRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.AddRecipeTranslationRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.CreateRecipeRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.RecipeIngredientRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.RecipeStepRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.RecipeStepTranslationRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.UpdateRecipeStepRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.UpdateRecipeTranslationRequest;
import es.uvigo.esei.tfg.dto.recipe.requests.UpdateRecipeStepTranslationRequest;
import es.uvigo.esei.tfg.dto.recipe.responses.RecipeDetailResponse;
import es.uvigo.esei.tfg.dto.recipe.responses.RecipeSummaryResponse;
// Entities
import es.uvigo.esei.tfg.entities.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.entities.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.entities.recipe.Recipe;
import es.uvigo.esei.tfg.entities.recipe.Recipe.Difficulty;
import es.uvigo.esei.tfg.entities.recipe.RecipeIngredient;
import es.uvigo.esei.tfg.entities.recipe.RecipeStep;
import es.uvigo.esei.tfg.entities.recipe.RecipeStep.StepType;
import es.uvigo.esei.tfg.entities.recipe.RecipeStepTranslation;
import es.uvigo.esei.tfg.entities.recipe.RecipeTranslation;
import es.uvigo.esei.tfg.entities.user.User;
import es.uvigo.esei.tfg.exceptions.DAOException;
import es.uvigo.esei.tfg.exceptions.ValidationException;
// Mappers
import es.uvigo.esei.tfg.mapper.recipe.RecipeIngredientMapper;
import es.uvigo.esei.tfg.mapper.recipe.RecipeRequestMapper;
import es.uvigo.esei.tfg.mapper.recipe.RecipeResponseMapper;
// Repositories
import es.uvigo.esei.tfg.repository.recipe.RecipeIngredientRepository;
import es.uvigo.esei.tfg.repository.recipe.RecipeRepository;
import es.uvigo.esei.tfg.repository.recipe.RecipeStepRepository;
import es.uvigo.esei.tfg.repository.catalog.IngredientRepository;
import es.uvigo.esei.tfg.repository.catalog.MeasurementUnitRepository;


public class RecipeManagmentService {
    private final static Logger LOG = Logger.getLogger(RecipeManagmentService.class.getName());

    private final RecipeRepository recipeRepository;
    private final RecipeStepRepository recipeStepRepository;
    private final IngredientRepository ingredientRepository;
    private final MeasurementUnitRepository measurementUnitRepository;
    private final UsersDAO usersDAO;

    public RecipeManagmentService(){
        this(
            new RecipeRepository(),
            new RecipeStepRepository(),
            new IngredientRepository(),
            new MeasurementUnitRepository(),
            new UsersDAO()
        );
    }

    public RecipeManagmentService(RecipeRepository recipeRepository, RecipeStepRepository recipeStepRepository,
        IngredientRepository ingredientRepository, MeasurementUnitRepository measurementUnitRepository, UsersDAO usersDAO) {
        this.recipeRepository = recipeRepository;
        this.recipeStepRepository = recipeStepRepository;
        this.ingredientRepository = ingredientRepository;
        this.measurementUnitRepository = measurementUnitRepository;
        this.usersDAO = usersDAO;
    }


    //============     CREATE     ============

    public RecipeDetailResponse createRecipe(CreateRecipeRequest request, String username, String locale) 
    throws ValidationException, DAOException, IllegalArgumentException {
        validateCreateRequest(request);

        final User user = usersDAO.getByUsername(username);

        final Recipe recipe = RecipeRequestMapper.toRecipeEntity(request, user);
        final RecipeTranslation translation =  RecipeRequestMapper.toRecipeTranslationEntity(request, recipe.getId(), locale);
        final List<RecipeIngredient> ingredients = resolveIngredients(request.getIngredients()); // ¿?¿¿
        final List<RecipeStep> steps = RecipeRequestMapper.toRecipeStepEntityList(request.getSteps(), locale);

        final Recipe saved = recipeRepository.save(recipe, translation, ingredients, steps);
        LOG.info("Recipe created successfully with id " + saved.getId());

        return getRecipebyId(saved.getId(), username, locale);
    }

    public RecipeDetailResponse addRecipeTranslation(long recipeId, AddRecipeTranslationRequest request, String username, String locale) 
    throws ValidationException, DAOException, IllegalArgumentException {
        validateAddTranslationRequest(request);
        
        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());
        
        if (recipeRepository.loadTranslationOrNull(recipeId, locale) != null) {
            throw new ValidationException("A translation for locale " + locale + " already exists for this recipe." +
                " Use the update translation endpoint to modify it instead.");
        }

        final List<RecipeStep> existingSteps = recipeStepRepository.findByRecipeId(recipeId, locale);
        validateStepTranslationIds(request.getSteps(), existingSteps);

        final RecipeTranslation translation = RecipeRequestMapper.toRecipeTranslationEntity(request, recipeId, locale);
        final List<RecipeStepTranslation> stepTranslations = RecipeRequestMapper.toRecipeStepTranslationEntityList(request.getSteps(), locale);

        recipeRepository.addTranslation(recipeId, translation, stepTranslations);
        LOG.info("Recipe translation added successfully for recipe " + recipeId + " with locale " + locale);

        return getRecipebyId(recipeId, username, locale);        
    }

    public RecipeDetailResponse addRecipeStep(long recipeId, AddRecipeStepRequest request, String username, String locale)
    throws ValidationException, DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());

        if (recipeRepository.loadTranslationOrNull(recipeId, locale) == null) {
            throw new ValidationException("Cannot add a step with locale " + locale + " because no translation exists for that locale." +
                " Add a translation for that locale first before adding steps with it.");
        }

        validateStepTimeFields(request.getDurationMinutes(), request.getType());
        final RecipeStep step = RecipeRequestMapper.toRecipeStepEntity(request, recipeId, locale);

        recipeStepRepository.save(step);
        LOG.info("Recipe step added successfully for recipe " + recipeId + " with locale " + locale);

        return getRecipebyId(recipeId, username, locale);
    }


    //============     READ     ============

    public RecipeDetailResponse getRecipebyId(long recipeId, String username, String locale)
    throws DAOException, IllegalArgumentException {
        final Recipe recipe = recipeRepository.findById(recipeId, locale);

        final User user = usersDAO.getByUsername(username);
        if (!recipe.isPublic() && recipe.getUser().getId() != user.getId()) {
            throw new IllegalArgumentException("Recipe not found");
        }

        // Load translation with fallback to ensure we have a valid locale for loading ingredients and steps
        final RecipeTranslation translation = recipeRepository.loadTranslationWithFallback(recipeId, locale);

        final List<RecipeIngredient> ingredients = recipeRepository.findIngredients(recipeId, locale);
        final List<RecipeStep> steps = recipeRepository.findSteps(recipeId, locale);

        return RecipeResponseMapper.toRecipeDetailResponse(recipe, translation, ingredients, steps);
    }

    public List<RecipeSummaryResponse> getPublicRecipes(String locale)
    throws DAOException {
        final List<Recipe> recipes;
        if (locale == null || locale.trim().isEmpty()) {
            recipes = recipeRepository.findPublic();
            return toSummaryResponseListWithFallback(recipes, null);
        }

        recipes = recipeRepository.findPublic(locale);
        return toSummaryResponseList(recipes, locale);       
    }

    public List<RecipeSummaryResponse> getUserRecipes(String username, String locale)
    throws DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        final List<Recipe> recipes = recipeRepository.findByUserId(user.getId());
        return toSummaryResponseListWithFallback(recipes, locale);
    }


    //============     UPDATE     ============

    public RecipeDetailResponse updateRecipe(long recipeId, CreateRecipeRequest request, String username, String locale)
    throws ValidationException, DAOException, IllegalArgumentException {
        validateCreateRequest(request);

        // Ensure the user is the owner of the recipe and get the user entity for later use
        final User user = usersDAO.getByUsername(username); 
        ensureRecipeOwnership(recipeId, user.getId());

        List<RecipeIngredient> ingredients = resolveIngredients(request.getIngredients());
        final Recipe newRecipe = RecipeRequestMapper.toRecipeEntity(request, user);
        newRecipe.setId(recipeId); 

        recipeRepository.update(newRecipe, ingredients);
        LOG.info("Recipe updated successfully with id " + recipeId);

        return getRecipebyId(recipeId, username, locale);
    }

    
    public RecipeDetailResponse updateRecipeTranslation(long recipeId, String locale, UpdateRecipeTranslationRequest request, String username)
    throws ValidationException, DAOException, IllegalArgumentException {
        validateUpdateTranslationRequest(request);

        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());

        if (recipeRepository.loadTranslationOrNull(recipeId, locale) == null) {
            throw new ValidationException("No existing translation found for locale " + locale + " to update." +
                " Use the add translation endpoint to create it instead.");
        }

        final List<RecipeStep> existingSteps = recipeStepRepository.findByRecipeId(recipeId, locale);
        validateStepTranslationIds(request.getSteps(), existingSteps);

        final RecipeTranslation updatedTranslation = RecipeRequestMapper.toRecipeTranslationEntity(request, recipeId, locale);
        final List<RecipeStepTranslation> stepTranslations = RecipeRequestMapper.toRecipeStepTranslationEntityList(request.getSteps(), locale);

        recipeRepository.updateTranslation(recipeId, locale, updatedTranslation, stepTranslations);
        LOG.info("Recipe translation updated successfully for recipe " + recipeId + " with locale " + locale);

        return getRecipebyId(recipeId, username, locale);
    }

    public RecipeDetailResponse updateRecipeStep(long recipeId, long stepId, UpdateRecipeStepRequest request, String username, String locale)
    throws ValidationException, DAOException, IllegalArgumentException {
        validateUpdateStepRequest(request);

        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());
        ensureStepBelongsToRecipe(stepId, recipeId);

        final RecipeStep step = recipeStepRepository.findById(stepId);
        step.setStepNumber(request.getStepNumber());
        if (request.getImagePath() != null) {
            step.setImagePath(request.getImagePath());
        }

        if (request.getDurationMinutes() != null) {
            step.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getType() != null) {
            step.setStepType(parseStepType(request.getType()));
        }

        validateStepTimeFields(step.getDurationMinutes(), step.getStepType().name());
        // Clear translations so the repository's update doesn't try to reconcile them here.
        step.setTranslations(new ArrayList<>());

        recipeStepRepository.update(step);
        LOG.info("Recipe step updated successfully for step " + stepId + " of recipe " + recipeId);

        return getRecipebyId(recipeId, username, locale);
    }

    public RecipeDetailResponse updateRecipeStepTranslation(long recipeId, long stepId, String locale, UpdateRecipeStepTranslationRequest request, String username)
    throws ValidationException, DAOException, IllegalArgumentException {
        validateUpdateStepTranslationRequest(request);

        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());
        ensureStepBelongsToRecipe(stepId, recipeId);

        final RecipeStepTranslation translation = RecipeRequestMapper.toRecipeStepTranslationEntity(request, stepId, locale);

        recipeStepRepository.reconcileTranslationsForLocale(Collections.singletonList(translation), null);
        LOG.info("Recipe step translation updated successfully for step " + stepId + " of recipe " + recipeId + " with locale " + locale);

        return getRecipebyId(recipeId, username, locale);
    }

    public void updateVisibility(long recipeId, boolean isPublic, String username)
    throws DAOException, IllegalArgumentException {
        User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());

        recipeRepository.updateVisibility(recipeId, isPublic);
        LOG.info("Recipe " + recipeId + " visibility updated to: " + isPublic);
    }

    //============     DELETE     ============

    public void deleteRecipe(long recipeId, String username)
    throws DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());

        recipeRepository.delete(recipeId);
        LOG.info("Recipe deleted successfully with id: " + recipeId);
    }

    public void deleteRecipeTranslation(long recipeId, String locale, String username) 
    throws ValidationException, IllegalArgumentException, DAOException {
        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());

        try {
            recipeRepository.deleteTranslation(recipeId, locale);
        } catch (IllegalArgumentException e) {
            // If the translation to delete is the only one left illegal argument exception will be thrown by the repository
            throw new ValidationException(e.getMessage());
        }
        LOG.info("Translation deleted successfully for recipe " + recipeId + " with locale " + locale);
    }

    public RecipeDetailResponse deleteRecipeStep(long recipeId, long stepId, String username, String locale)
    throws DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        ensureRecipeOwnership(recipeId, user.getId());
        ensureStepBelongsToRecipe(stepId, recipeId);

        recipeStepRepository.delete(stepId);
        LOG.info("Recipe step deleted successfully for step " + stepId + " of recipe " + recipeId);

        return getRecipebyId(recipeId, username, locale);
    }

    //==========    VALIDATION    ==========

    /**
     * Validates the fields of a {@link CreateRecipeRequest} to 
     * ensure that all required information is present and correctly formatted.
     *
     * @param request the create recipe request to validate
     * @throws ValidationException if the request is invalid
     */
    private void validateCreateRequest(CreateRecipeRequest request)
    throws ValidationException {
        if (request == null) throw new ValidationException("Request can't be null");

        if (request.getLocale() == null || request.getLocale().trim().isEmpty()) throw new ValidationException("Locale is required");
        
        if (request.getTitle() == null || request.getTitle().isEmpty()) throw new ValidationException("Recipe title is required");
        
        if (request.getServings() < 1) throw new ValidationException("Servings must be a positive integer");

        if (request.getIngredients() == null || request.getIngredients().isEmpty()) throw new ValidationException("At least one ingredient is required");

        if (request.getSteps() == null || request.getSteps().isEmpty()) throw new ValidationException("At least one step is required");

        for (RecipeIngredientRequest ingredient : request.getIngredients()) {
            if (ingredient.getIngredientId() == null) throw new ValidationException("Ingredient ID is required for all ingredients");

            if (ingredient.getQuantity() == null || ingredient.getQuantity().compareTo(BigDecimal.ZERO) <= 0) throw new ValidationException("Ingredient quantity must be greater than 0");
        
            if (ingredient.getUnitId() == null) throw new ValidationException("Unit id is required for all ingredients");
        }

        for (RecipeStepRequest step : request.getSteps()) {
            if (step.getStepNumber() < 1) throw new ValidationException("Step number must be a positive integer");

            if (step.getDescription() == null || step.getDescription().isEmpty()) throw new ValidationException("Step description is required for all steps");
        }
    }

    /**
     * Validates the duration and type fields of a recipe step to ensure they are consistent and correctly formatted.
     *
     * @param durationMinutes the duration of the step in minutes, can be null if not provided
     * @param type the type of the step, expected to be a valid StepType value as a string
     * @throws ValidationException if the duration is negative, or if the type is WAIT and duration is not a positive integer
     */
    private void validateStepTimeFields(Integer durationMinutes, String type)
    throws ValidationException {
        final StepType parsedStepType = parseStepType(type);
        if (durationMinutes != null && durationMinutes < 0) {
            throw new ValidationException("Step duration cannot be negative");
        }
        if (parsedStepType == StepType.WAIT && (durationMinutes == null || durationMinutes <= 0)  ) {
            throw new ValidationException("WAIT steps require a positive duration in minutes");
        }
    }

    private StepType parseStepType(String type)
    throws ValidationException {
        if (type == null || type.trim().isEmpty()) return StepType.PREPARATION; // default step type
        try {
            return StepType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid step type: " + type + ". Valid types are: PREPARATION, COOKING, WAIT");
        }
    }

    /**
     * Validates the fields of an {@link AddRecipeTranslationRequest} to ensure 
     * that all required information is present and correctly formatted 
     * for adding a new translation to an existing recipe.
     * 
     * @param request the add recipe translation request to validate
     * @throws ValidationException if the request is invalid
     */    
    private void validateAddTranslationRequest(AddRecipeTranslationRequest request)
    throws ValidationException {
        if (request == null) throw new ValidationException("Request cannot be null");

        if (request.getLocale() == null || request.getLocale().trim().isEmpty()) throw new ValidationException("Locale is required");

        if (request.getTitle() == null || request.getTitle().isEmpty()) throw new ValidationException("Recipe title is required");
    }

    private void validateStepTranslationIds(List<RecipeStepTranslationRequest> stepTranslations, List<RecipeStep> existingSteps)
    throws ValidationException {
        if (stepTranslations == null || stepTranslations.size() != existingSteps.size()) {
            throw new ValidationException("The number of step translations must match the number of existing steps for the recipe.");
        }

        final List<Long> existingStepIds = new ArrayList<>();
        for (RecipeStep step : existingSteps) existingStepIds.add(step.getId());

        final List<Long> seenIds = new ArrayList<>();
        for (RecipeStepTranslationRequest request : stepTranslations) {
            if (request.getStepId() <= 0 || !existingStepIds.contains(request.getStepId())) {
                throw new ValidationException("Each step translation must reference a valid existing step ID. Invalid step ID: " + request.getStepId());
            }
            if (seenIds.contains(request.getStepId())) {
                throw new ValidationException("Duplicate step ID found in translations: " + request.getStepId());
            }
            seenIds.add(request.getStepId());
        }
    }

    private void validateUpdateTranslationRequest(UpdateRecipeTranslationRequest request)
    throws ValidationException {
        if (request == null) throw new ValidationException("Request cannot be null");
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) throw new ValidationException("Recipe title is required");
    }

    private void validateUpdateStepRequest(UpdateRecipeStepRequest request)
    throws ValidationException {
        if (request == null) throw new ValidationException("Request cannot be null");
        if (request.getStepNumber() == null || request.getStepNumber() < 1) throw new ValidationException("Step number must be a positive integer");
    }

    private void validateUpdateStepTranslationRequest(UpdateRecipeStepTranslationRequest request)
    throws ValidationException {
        if (request == null) throw new ValidationException("Request cannot be null");
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) throw new ValidationException("Step description is required");
    }

    //==========    AUTHORIZATION    ==========

    private void ensureRecipeOwnership(long recipeId, long userId)
    throws DAOException, IllegalArgumentException {
        if (!recipeRepository.isOwner(recipeId, userId)) {
            throw new IllegalArgumentException("Access denied: you are not owner of the recipe");
        }
    }

    private void ensureStepBelongsToRecipe(long stepId, long recipeId)
    throws DAOException, IllegalArgumentException {
        final RecipeStep step = recipeStepRepository.findById(stepId);
        if (step.getRecipe().getId() != recipeId) {
            throw new IllegalArgumentException("Step with id " + stepId + " does not belong to recipe with id " + recipeId);
        }
    }    

    //==========    DTO → ENTITY MAPPING    ==========
    
    private List<RecipeIngredient> resolveIngredients(List<RecipeIngredientRequest> ingredients)
    throws ValidationException, DAOException {
        final List<RecipeIngredient> resolved = new LinkedList<>();
        
        for (RecipeIngredientRequest ingredientRequest : ingredients) {
            
            final Ingredient ingredient = ingredientRepository.findById(ingredientRequest.getIngredientId());
            
            final MeasurementUnit unit = measurementUnitRepository.findById(ingredientRequest.getUnitId());

            resolved.add(RecipeIngredientMapper.toEntity(ingredientRequest, ingredient, unit));
        }

        return resolved;
    }


    //==========    ENTITY → DTO MAPPING    ==========
    
    private List<RecipeSummaryResponse> toSummaryResponseList(List<Recipe> recipes, String locale)
    throws DAOException {
        final List<RecipeSummaryResponse> summaries = new LinkedList<>();
        for (Recipe recipe : recipes) {
            final RecipeTranslation translation = recipeRepository.loadTranslationOrNull(recipe.getId(), locale);
            summaries.add(RecipeResponseMapper.toRecipeSummaryResponse(recipe, translation));
        }
        return summaries;
    }


    private List<RecipeSummaryResponse> toSummaryResponseListWithFallback(List<Recipe> recipes, String locale)
    throws DAOException {
        final List<RecipeSummaryResponse> summaries = new LinkedList<>();
        for (Recipe recipe : recipes) {
            final RecipeTranslation translation = recipeRepository.loadTranslationWithFallback(recipe.getId(), locale);
            summaries.add(RecipeResponseMapper.toRecipeSummaryResponse(recipe, translation));
        }
        return summaries;
    }

}
