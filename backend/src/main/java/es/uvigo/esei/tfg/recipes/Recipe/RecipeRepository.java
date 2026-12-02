package es.uvigo.esei.tfg.recipes.Recipe;

import es.uvigo.esei.tfg.common.persistence.DAO;

import static java.util.Objects.requireNonNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.recipes.Recipe.RecipeDAO;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeTranslationDAO;
import es.uvigo.esei.tfg.user.User.UsersDAO;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredient;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStep;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepTranslation;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeTranslation;
import es.uvigo.esei.tfg.recipes.Recipe.StepTimeAggregate;
import es.uvigo.esei.tfg.user.User.User;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredientRepository;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepRepository;

/**
 * Repository class for the {@link Recipe} entity.
 * 
 * <p>Coordinates {@link RecipeDAO}, {@link RecipeTranslationDAO}, {@link RecipeStepRepository},
 * {@link RecipeIngredientRepository} and {@link UsersDAO} so a recipe and all its child
 * collections (translations, ingredients with their references hydrated, steps with their
 * translations) are exposed as a single aggregate.</p>
 */
public class RecipeRepository extends BaseRepository {
    private static final Logger LOG = Logger.getLogger(RecipeRepository.class.getName());

    private static final String DEFAULT_LOCALE = "en";

    private final RecipeDAO recipeDAO;
    private final RecipeTranslationDAO recipeTranslationDAO;
    private final RecipeStepRepository recipeStepRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;
    private final UsersDAO usersDAO;

    public RecipeRepository() {
        this(
            new RecipeDAO(),
            new RecipeTranslationDAO(),
            new RecipeStepRepository(),
            new RecipeIngredientRepository(),
            new UsersDAO()
        );
    }

    public RecipeRepository(
        RecipeDAO recipeDAO,
        RecipeTranslationDAO recipeTranslationDAO,
        RecipeStepRepository recipeStepRepository,
        RecipeIngredientRepository recipeIngredientRepository,
        UsersDAO usersDAO
    ) {
        this.recipeDAO = requireNonNull(recipeDAO, "Recipe DAO cannot be null");
        this.recipeTranslationDAO = requireNonNull(recipeTranslationDAO, "Recipe translation DAO cannot be null");
        this.recipeStepRepository = requireNonNull(recipeStepRepository, "Recipe step repository cannot be null");
        this.recipeIngredientRepository = requireNonNull(recipeIngredientRepository, "Recipe ingredient repository cannot be null");
        this.usersDAO = requireNonNull(usersDAO, "Users DAO cannot be null");
    }   

    //============     READ     ============
    
    //------------     Single Recipe (Hydrated)     ------------


    public Recipe findById(long recipeId)
    throws DAOException, IllegalArgumentException {
        return findById(recipeId, null);
    }

    /**
     * Finds a {@link Recipe} by its identifier, with optional locale for translations.
     * Recipe is completely hydrated: all translations, ingredients 
     * (with their ingredient, category and measurement unit) 
     * and steps (with their translations) and the author user are fetched.
     * 
     * @param recipeId the identifier of the {@link Recipe} to find.
     * @param locale the locale to use for fetching translations (optional).
     * @return the found {@link Recipe}.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided id is not valid.
     */
    public Recipe findById(long recipeId, String locale)
    throws DAOException, IllegalArgumentException {
        final Recipe recipe = recipeDAO.get(recipeId);
        if (recipe == null) {
            throw new IllegalArgumentException("No recipe found with id: " + recipeId);
        }

        // Hydrate user
        if (recipe.getUser() != null && recipe.getUser().getId() > 0) {
            try {
                recipe.setUser(usersDAO.get(recipe.getUser().getId()));
            } catch (IllegalArgumentException e) {
                LOG.warning("Recipe with id " + recipeId + " has an invalid user reference: " + e.getMessage());
            }
        }

        List<RecipeTranslation> translations;
        if (locale == null) {
             translations = recipeTranslationDAO.getByRecipeId(recipeId);
        } else {
            try {
                translations = Collections.singletonList(loadTranslationWithFallback(recipeId, locale));
            } catch (DAOException notFound) {
                translations = Collections.emptyList();
            }
        }

        recipe.setTranslations(translations);

        attachAggregateTimes(Collections.singletonList(recipe));

        return recipe;
    }

    /**
     * Finds only the row of a recipe (no translations, ingredients, steps or times).
     *
     * @param recipeId the identifier of the recipe.
     * @return the recipe, or null if it does not exist.
     * @throws DAOException if there is an error while accessing the database.
     */
    public Recipe findBasicById(long recipeId)
    throws DAOException {
        return recipeDAO.get(recipeId);
    }

    /**
     * Loads the recipe ingredients fully hydrated for a given locale
     * 
     * @param recipeId the identifier of the recipe for which to find ingredients.
     * @param locale the locale to use for fetching ingredient and measurement unit translations (optional).
     * @return a list of {@link RecipeIngredient} objects associated with the specified recipe.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<RecipeIngredient> findIngredients(long recipeId, String locale)
    throws DAOException {
        return recipeIngredientRepository.findByRecipeId(recipeId, locale);
    }

    /**
     * Loads the recipe steps fully hydrated for a given locale
     * 
     * @param recipeId the identifier of the recipe for which to find steps.
     * @param locale the locale to use for fetching step translations (optional).
     * @return a list of {@link RecipeStep} objects associated with the specified recipe.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<RecipeStep> findSteps(long recipeId, String locale)
    throws DAOException {
        return recipeStepRepository.findByRecipeId(recipeId, locale);
    }

    //------------     Translations     ------------

    /**
     * Loads a recipe translation for a given locale, with fallback 
     * to the first available translation if not found.
     * 
     * @param recipeId the identifier of the recipe for which to find the translation.
     * @param locale the locale to use for fetching the translation (optional).
     * @return the {@link RecipeTranslation} matching the locale, or the first available translation if not found.
     * @throws DAOException if there is an error while accessing the database.
     */
    public RecipeTranslation loadTranslationWithFallback(long recipeId, String locale)
    throws DAOException {
        if (locale != null) {
            final RecipeTranslation translation = recipeTranslationDAO.getByRecipeIdAndLocale(recipeId, locale);
            if (translation != null) {
                return translation;
            }
        }
        final List<RecipeTranslation> allTranslations = recipeTranslationDAO.getByRecipeId(recipeId);
        if (allTranslations.isEmpty()) {
            throw new DAOException("No translations found for recipe with id: " + recipeId);
        }

        return allTranslations.get(0);
    }

    /**
     * Returns a list of all available locale codes for a recipe's translations.
     * 
     * @param recipeId the identifier of the recipe for which to find available locales.
     * @return a list of locale codes.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<String> getAvailableLocales(long recipeId)
    throws DAOException {
        return recipeTranslationDAO.getAvailableLocales(recipeId);
    }

    /**
     * Loads a recipe translation for a given locale, returning null if not found.
     * 
     * @param recipeId the identifier of the recipe for which to find the translation.
     * @param locale the locale to use for fetching the translation (optional).
     * @return the {@link RecipeTranslation} matching the locale, or null if not found.
     * @throws DAOException if there is an error while accessing the database.
     */
    public RecipeTranslation loadTranslationOrNull(long recipeId, String locale)
    throws DAOException{
        return recipeTranslationDAO.getByRecipeIdAndLocale(recipeId, locale);    
    }

    //------------     Listings (for summaries)     ------------

    /**
     * Finds all public recipes, only the recipe data and 
     * the translation for the specified locale (or fallback) are loaded.
     * Ingredients, steps and user data are not loaded.
     * 
     * @param locale the locale to use for fetching translations (optional).
     * @return a list of public {@link Recipe} objects.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<Recipe> findPublic()
    throws DAOException {
        final List<Recipe> recipes = recipeDAO.getPublic();
        attachAggregateTimes(recipes);
        return recipes;
    }

    /**
     * Searches the public recipes translated into the criteria locale that match all its filters.
     * Only the recipe data, the translation for that locale and the aggregated step times are loaded.
     * Ingredients and steps are not loaded.
     *
     * @param criteria the search filters (its locale is required).
     * @return a list of matching public {@link Recipe} objects.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<Recipe> searchPublic(RecipeSearchCriteria criteria)
    throws DAOException {
        final List<Recipe> recipes = recipeDAO.searchPublic(criteria);
        attachAggregateTimes(recipes);
        return recipes;
    }

    /**
     * Finds all recipes created by a specific user, only the recipe data and
     * the translation for the specified locale (or fallback) are loaded.
     * Ingredients, steps and user data are not loaded.
     *
     * @param userId the identifier of the user whose recipes to find.
     * @return a list of {@link Recipe} objects created by the specified user.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<Recipe> findByUserId(long userId)
            throws DAOException {
        final List<Recipe> recipes = recipeDAO.getByUserId(userId);
        attachAggregateTimes(recipes);
        return recipes;
    }

    /**
     * Finds the recipes with the given identifiers, in the same order as the identifiers.
     * Only the recipe data, the author's username and the aggregated step times are loaded.
     * Identifiers that do not exist are skipped.
     *
     * @param ids the identifiers of the recipes to find, in the desired order.
     * @return the found {@link Recipe} objects, ordered like ids.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<Recipe> findByIds(List<Long> ids)
    throws DAOException {
        final List<Recipe> found = recipeDAO.getByIds(ids);

        final Map<Long, Recipe> byId = new HashMap<>();
        for (Recipe recipe : found) byId.put(recipe.getId(), recipe);

        final List<Recipe> ordered = new ArrayList<>();
        for (Long id : ids) {
            final Recipe recipe = byId.get(id);
            if (recipe != null) ordered.add(recipe);
        }

        attachAggregateTimes(ordered);
        return ordered;
    }

    //============     OWNERSHIP / VISIBILITY     ============

    /**
     * Checks if a user is the owner of a specific recipe.
     * 
     * @param recipeId the identifier of the recipe to check.
     * @param userId the identifier of the user to check.
     * @return true if the user is the owner of the recipe, false otherwise.
     * @throws DAOException if there is an error while accessing the database.
     */
    public boolean isOwner(long recipeId, long userId)
    throws DAOException {
        return recipeDAO.isOwner(recipeId, userId);
    }

    /**
     * Updates the visibility of a recipe (public or private).
     * 
     * @param recipeId the identifier of the recipe to update.
     * @param isPublic true to make the recipe public, false to make it private.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided recipeId is not valid.
     */
    public void updateVisibility(long recipeId, boolean isPublic)
    throws DAOException, IllegalArgumentException {
        recipeDAO.updateVisibility(recipeId, isPublic); 
    }

    //============     WRITE     ============

    /**
     * Saves a new recipe along with its associated data.
     * 
     * @param recipe the recipe to save.
     * @param translation the translation for the recipe.
     * @param ingredients the list of ingredients for the recipe.
     * @param steps the list of steps for the recipe.
     * @return the saved recipe.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if any of the provided parameters is invalid.
     */
    public Recipe save(Recipe recipe, RecipeTranslation translation, 
        List<RecipeIngredient> ingredients, List<RecipeStep> steps)
    throws DAOException, IllegalArgumentException {
        requireNonNull(recipe, "Recipe cannot be null");
        requireNonNull(translation, "Recipe translation cannot be null");

        Connection conn = null;
        try {
            conn = recipeDAO.getConnection(null);
            conn.setAutoCommit(false);

            // Recipe
            final Recipe persistedRecipe = recipeDAO.create(recipe, conn);

            // Recipe translation
            translation.setRecipeId(persistedRecipe.getId());
            recipeTranslationDAO.create(translation, conn);
            persistedRecipe.addTranslation(translation);

            // Recipe ingredients
            if (ingredients != null && !ingredients.isEmpty()) {
                recipeIngredientRepository.saveAllForRecipe(ingredients, persistedRecipe.getId(), conn);
            }

            // Recipe steps
            if (steps != null && !steps.isEmpty()) {
                recipeStepRepository.saveAllForRecipe(steps, persistedRecipe.getId(), conn);
            }

            conn.commit();
            LOG.info("Recipe with id " + persistedRecipe.getId() + " created successfully with all related data.");
            return persistedRecipe;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    /**
     * Updates an existing recipe along with its associated data.
     * 
     * @param recipe the recipe to update.
     * @param ingredients the list of ingredients for the recipe.
     * @return the updated recipe.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if any of the provided parameters is invalid.
     */
    public Recipe update(Recipe recipe, List<RecipeIngredient> ingredients)
    throws DAOException, IllegalArgumentException {
        requireNonNull(recipe, "Recipe cannot be null");

        Connection conn = null;
        try {
            conn = recipeDAO.getConnection(null);
            conn.setAutoCommit(false);

            recipeDAO.update(recipe, conn);

            recipeIngredientRepository.deleteByRecipeId(recipe.getId(), conn);
            if (ingredients != null && !ingredients.isEmpty()) {
                recipeIngredientRepository.saveAllForRecipe(ingredients, recipe.getId(), conn);
            }

            conn.commit();
            LOG.info("Recipe with id " + recipe.getId() + " updated successfully with all related data.");
            return recipe;


        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    //============     DELETE     ============

    /**
     * Deletes a recipe along with all its associated data (translations, ingredients, steps).
     * 
     * @param recipeId the identifier of the recipe to delete.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided recipeId is not valid.
     */
    public void delete(long recipeId)
    throws DAOException, IllegalArgumentException {
        Connection conn = null;
        try {
            conn = recipeDAO.getConnection(null);
            conn.setAutoCommit(false);

            recipeIngredientRepository.deleteByRecipeId(recipeId, conn);
            recipeStepRepository.deleteByRecipeId(recipeId, conn);
            recipeDAO.delete(recipeId, conn);

            conn.commit();
            LOG.info("Recipe with id " + recipeId + " deleted successfully with all related data.");

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    //============     TRANSLATIONS     ============

    public RecipeTranslation addTranslation(long recipeId, RecipeTranslation recipeTranslation,
        List<RecipeStepTranslation> stepTranslations)
    throws DAOException, IllegalArgumentException {
        requireNonNull(recipeTranslation, "Recipe translation cannot be null");
        recipeTranslation.setRecipeId(recipeId);

        Connection conn = null;
        try {
            conn = recipeDAO.getConnection(null);
            conn.setAutoCommit(false);

            recipeTranslationDAO.create(recipeTranslation, conn);

            if (stepTranslations != null && !stepTranslations.isEmpty()) {
                recipeStepRepository.reconcileTranslationsForLocale(stepTranslations, conn);
            }

            conn.commit();
            LOG.info("Translation '" + recipeTranslation.getLocale() + "' for recipe with id " + recipeId + " added successfully.");
            return recipeTranslation;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    public RecipeTranslation updateTranslation(long recipeId, String locale, 
        RecipeTranslation recipeTranslation, List<RecipeStepTranslation> stepTranslations)
    throws DAOException, IllegalArgumentException {
        requireNonNull(recipeTranslation, "Recipe translation cannot be null");
        recipeTranslation.setRecipeId(recipeId);
        recipeTranslation.setLocale(locale);

        Connection conn = null;
        try {
            conn = recipeTranslationDAO.getConnection(null);
            conn.setAutoCommit(false);

            recipeTranslationDAO.update(recipeTranslation, conn);

            if (stepTranslations != null && !stepTranslations.isEmpty()) {
                recipeStepRepository.reconcileTranslationsForLocale(stepTranslations, conn);
            }

            conn.commit();
            LOG.info("Translation '" + locale + "' for recipe with id " + recipeId + " updated successfully.");
            return recipeTranslation;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    public void deleteTranslation(long recipeId, String locale)
    throws DAOException, IllegalArgumentException {
        final List<String> availableLocales = recipeTranslationDAO.getAvailableLocales(recipeId);
        if (availableLocales.size() <= 1) {
            throw new IllegalArgumentException("Cannot delete the only available translation for recipe with id: " + recipeId);
        }

        Connection conn = null;
        try {
            conn = recipeTranslationDAO.getConnection(null);
            conn.setAutoCommit(false);

            recipeTranslationDAO.deleteByRecipeIdAndLocale(recipeId, locale, conn);
            recipeStepRepository.deleteTranslationsByRecipeIdAndLocale(recipeId, locale, conn);

            conn.commit();
            LOG.info("Translation '" + locale + "' for recipe with id " + recipeId + " deleted successfully.");

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    //============     INTERNAL HELPERS     ============

    /**
     * Attaches aggregate times and step count to a list of recipes.
     * @param recipes the list of recipes to attach times and step count to
     * @throws DAOException if an error occurs while fetching the aggregate times
     */
    private void attachAggregateTimes(List<Recipe> recipes)
    throws DAOException {
        if (recipes == null || recipes.isEmpty()) return;

        final Set<Long> ids = new HashSet<>();
        for (Recipe recipe : recipes) ids.add(recipe.getId());

        final Map<Long, StepTimeAggregate> timesByRecipeId = recipeStepRepository.sumDurationByRecipeIds(ids);
        for (Recipe recipe : recipes) {
            final StepTimeAggregate times = timesByRecipeId.getOrDefault(recipe.getId(), StepTimeAggregate.zero());
            recipe.setPreparationTime(times.getPreparationMinutes());
            recipe.setCookingTime(times.getCookingMinutes());
            recipe.setWaitingTime(times.getWaitingMinutes());
            recipe.setStepCount(times.getStepCount());
        }
    }

    /**
     * Convenience to pre-populate a translations list on a recipe based on a single locale's
     * fetch with a fallback. Used by callers that build summary responses and don't want to
     * touch the DAOs directly.
     */
    private Recipe attachTranslation(Recipe recipe, String locale)
    throws DAOException {
        if (recipe == null) return null;
        final RecipeTranslation translation = loadTranslationWithFallback(recipe.getId(), locale);
        final List<RecipeTranslation> list = new ArrayList<>();
        list.add(translation);
        recipe.setTranslations(list);
        return recipe;
    }

}
