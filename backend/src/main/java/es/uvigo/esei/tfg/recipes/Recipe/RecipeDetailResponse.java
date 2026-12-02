package es.uvigo.esei.tfg.recipes.Recipe;

import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredientResponse;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepResponse;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenResponse;

import java.util.List;
import java.time.LocalDate;

/**
 * A DTO that represents the detailed information of a recipe, including ingredients and steps.
 *
 * Used in endpoints that return a single recipe with all its details.
 */
public class RecipeDetailResponse {

    private long id;
    private RecipeTranslationResponse translation;
    private List<String> availableLocales; // List of available locales for this recipe
    private int preparationTime;
    private int cookingTime;
    private int waitingTime;
    private int activeTime; // preparationTime + cookingTime
    private int totalTime;  // preparationTime + cookingTime + waitingTime
    private String difficulty;
    private int servings;
    private boolean isPublic;
    private boolean isLunchbox;
    private String imagePath;
    private long authorId;
    private String authorUsername;
    private long rootRecipeId; // For variations, null if it's not a variation
    private LocalDate creationDate;
    private LocalDate lastUpdateDate;
    private List<RecipeIngredientResponse> ingredients;
    private List<RecipeStepResponse> steps;
    private List<AllergenResponse> allergens;

    // Constructor needed for JSON conversion
    public RecipeDetailResponse() {}

    public RecipeDetailResponse(
        long id,
        RecipeTranslationResponse translation,
        List<String> availableLocales,
        int preparationTime,
        int cookingTime,
        int waitingTime,
        int activeTime,
        int totalTime,
        String difficulty,
        int servings,
        boolean isPublic,
        boolean isLunchbox,
        String imagePath,
        long authorId,
        String authorUsername,
        long rootRecipeId,
        LocalDate creationDate,
        LocalDate lastUpdateDate,
        List<RecipeIngredientResponse> ingredients,
        List<RecipeStepResponse> steps,
        List<AllergenResponse> allergens
    ) {
        this.id = id;
        this.translation = translation;
        this.availableLocales = availableLocales;
        this.preparationTime = preparationTime;
        this.cookingTime = cookingTime;
        this.waitingTime = waitingTime;
        this.activeTime = activeTime;
        this.totalTime = totalTime;
        this.difficulty = difficulty;
        this.servings = servings;
        this.isPublic = isPublic;
        this.isLunchbox = isLunchbox;
        this.imagePath = imagePath;
        this.authorId = authorId;
        this.authorUsername = authorUsername;
        this.rootRecipeId = rootRecipeId;
        this.creationDate = creationDate;
        this.lastUpdateDate = lastUpdateDate;
        this.ingredients = ingredients;
        this.steps = steps;
        this.allergens = allergens;
    }

    // Getters and setters

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public RecipeTranslationResponse getTranslation() { return translation; }
    public void setTranslation(RecipeTranslationResponse translation) { this.translation = translation; }

    public List<String> getAvailableLocales() { return availableLocales; }
    public void setAvailableLocales(List<String> availableLocales) { this.availableLocales = availableLocales; }

    public int getPreparationTime() { return preparationTime; }
    public void setPreparationTime(int preparationTime) { this.preparationTime = preparationTime; }

    public int getCookingTime() { return cookingTime; }
    public void setCookingTime(int cookingTime) { this.cookingTime = cookingTime; }

    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int waitingTime) { this.waitingTime = waitingTime; }

    public int getActiveTime() { return activeTime; }
    public void setActiveTime(int activeTime) { this.activeTime = activeTime; }

    public int getTotalTime() { return totalTime; }
    public void setTotalTime(int totalTime) { this.totalTime = totalTime; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }

    public boolean isLunchbox() { return isLunchbox; }
    public void setLunchbox(boolean isLunchbox) { this.isLunchbox = isLunchbox; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public long getAuthorId() { return authorId; }
    public void setAuthorId(long authorId) { this.authorId = authorId; }

    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }

    public long getRootRecipeId() { return rootRecipeId; }
    public void setRootRecipeId(long rootRecipeId) { this.rootRecipeId = rootRecipeId; }

    public LocalDate getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDate creationDate) { this.creationDate = creationDate; }

    public LocalDate getLastUpdateDate() { return lastUpdateDate; }
    public void setLastUpdateDate(LocalDate lastUpdateDate) { this.lastUpdateDate = lastUpdateDate; }

    public List<RecipeIngredientResponse> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredientResponse> ingredients) { this.ingredients = ingredients; }

    public List<RecipeStepResponse> getSteps() { return steps; }
    public void setSteps(List<RecipeStepResponse> steps) { this.steps = steps; }

    public List<AllergenResponse> getAllergens() { return allergens; }
    public void setAllergens(List<AllergenResponse> allergens) { this.allergens = allergens; }

}