package es.uvigo.esei.tfg.recipes.RecipeIngredient;

import static java.util.Objects.requireNonNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredient;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.recipes.RecipeIngredient.RecipeIngredientDAO;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientRepository;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitRepository;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

public class RecipeIngredientRepository extends BaseRepository {
    private static final Logger LOG = Logger.getLogger(RecipeIngredientRepository.class.getName());

    private final RecipeIngredientDAO recipeIngredientDAO;
    private final IngredientRepository ingredientRepository;
    private final MeasurementUnitRepository measurementUnitRepository;

    public RecipeIngredientRepository() {
        this(
            new RecipeIngredientDAO(), 
            new IngredientRepository(), 
            new MeasurementUnitRepository()
        );
    }

    public RecipeIngredientRepository(RecipeIngredientDAO recipeIngredientDAO, 
        IngredientRepository ingredientRepository, MeasurementUnitRepository measurementUnitRepository) {
        this.recipeIngredientDAO = requireNonNull(recipeIngredientDAO, "RecipeIngredientDAO cannot be null");
        this.ingredientRepository = requireNonNull(ingredientRepository, "IngredientRepository cannot be null");
        this.measurementUnitRepository = requireNonNull(measurementUnitRepository, "MeasurementUnitRepository cannot be null");
    }
    
    //============     READ     ============

    /**
     * Finds a {@link RecipeIngredient} by its identifier.
     * 
     * @param id the identifier of the {@link RecipeIngredient} to find.
     * @return the found {@link RecipeIngredient}.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided id is not valid.
     */
    public RecipeIngredient findById(long id)
    throws DAOException, IllegalArgumentException {
        return findById(id, null);
    }

    /**
     * Finds a {@link RecipeIngredient} by its identifier, with optional locale for translations.
     * 
     * @param id the identifier of the {@link RecipeIngredient} to find.
     * @param locale the locale to use for fetching ingredient and measurement unit translations (optional).
     * @return the found {@link RecipeIngredient}.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided id is not valid.
     */
    public RecipeIngredient findById(long id, String locale)
    throws DAOException, IllegalArgumentException {
        final RecipeIngredient recipeIngredient = this.recipeIngredientDAO.get(id);
        hydrate(Collections.singletonList(recipeIngredient), locale);
        return recipeIngredient;
    }

    /**
     * Finds all {@link RecipeIngredient} objects associated with a specific recipe.
     * 
     * @param recipeId the identifier of the recipe for which to find ingredients.
     * @return a list of {@link RecipeIngredient} objects.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<RecipeIngredient> findByRecipeId(long recipeId)
    throws DAOException {
        return findByRecipeId(recipeId, null);
    }

    /**
    * Finds all {@link RecipeIngredient} objects associated with a specific recipe, with optional locale for translations.
    * 
    * @param recipeId the identifier of the recipe for which to find ingredients.
    * @param locale the locale to use for fetching ingredient and measurement unit translations (optional).
    * @return a list of {@link RecipeIngredient} objects.
    * @throws DAOException if there is an error while accessing the database.
    */
    public List<RecipeIngredient> findByRecipeId(long recipeId, String locale)
    throws DAOException {
        final List<RecipeIngredient> recipeIngredients = recipeIngredientDAO.getByRecipeId(recipeId);
        if (recipeIngredients.isEmpty()) return recipeIngredients;  // Empty list

        hydrate(recipeIngredients, locale);
        return recipeIngredients;
    }

    //============     WRITE     ============

    /**
     * Persists a new {@link RecipeIngredient} to the database. 
     * Ingredient, MeasurementUnit and Recipe associations must be set with valid identifiers.
     * 
     * @param recipeIngredient the {@link RecipeIngredient} to save.
     * @return the saved {@link RecipeIngredient} with its generated identifier.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided recipeIngredient is null or invalid.
     */
    public RecipeIngredient save(RecipeIngredient recipeIngredient)
    throws DAOException, IllegalArgumentException {
        requireNonNull(recipeIngredient, "RecipeIngredient cannot be null");
        return recipeIngredientDAO.create(recipeIngredient);
    }

    /**
     * Persists a list of {@link RecipeIngredient} objects associated with a specific recipe. 
     * Ingredient, MeasurementUnit and Recipe associations must be set with valid identifiers.
     * 
     * @param recipeIngredients the list of {@link RecipeIngredient} objects to save.
     * @param recipeId the identifier of the recipe to which these ingredients belong.
     * @return the list of saved {@link RecipeIngredient} objects with their generated identifiers.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided list is null, empty, or contains invalid entries.
     */ 
    public List<RecipeIngredient> saveAllForRecipe(List<RecipeIngredient> recipeIngredients, long recipeId) 
    throws DAOException, IllegalArgumentException {
        return saveAllForRecipe(recipeIngredients, recipeId, null);
    }

    /**
     * Persists a list of {@link RecipeIngredient} objects associated with a specific recipe, using an external database connection. 
     * Ingredient, MeasurementUnit and Recipe associations must be set with valid identifiers.
     * 
     * @param recipeIngredients the list of {@link RecipeIngredient} objects to save.
     * @param recipeId the identifier of the recipe to which these ingredients belong.
     * @param externalConnection an existing database connection to use for this operation (optional).
     * @return the list of saved {@link RecipeIngredient} objects with their generated identifiers.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided list is null, empty, or contains invalid entries.
     */
    public List<RecipeIngredient> saveAllForRecipe(List<RecipeIngredient> recipeIngredients, long recipeId, Connection externalConnection) 
    throws DAOException, IllegalArgumentException {
        if (recipeIngredients == null || recipeIngredients.isEmpty()) {
            return Collections.emptyList();
        }
        return recipeIngredientDAO.createAllForRecipe(recipeIngredients, recipeId, externalConnection);
    }

    /**
     * Updates an existing {@link RecipeIngredient} in the database. 
     * Ingredient, MeasurementUnit and Recipe associations must be set with valid identifiers.
     * 
     * @param recipeIngredient the {@link RecipeIngredient} to update.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided recipeIngredient is null or invalid.
     */
    public void update(RecipeIngredient recipeIngredient)
    throws DAOException, IllegalArgumentException {
        requireNonNull(recipeIngredient, "RecipeIngredient cannot be null");
        recipeIngredientDAO.update(recipeIngredient);
    }

    /**
     * Replaces all {@link RecipeIngredient} objects associated with a specific recipe by a new list. 
     * This method deletes all existing ingredients for the recipe and then saves the new list.
     * Ingredient, MeasurementUnit and Recipe associations must be set with valid identifiers.
     * 
     * @param ingredients the new list of {@link RecipeIngredient} objects to associate with the recipe.
     * @param recipeId the identifier of the recipe for which to replace ingredients.
     * @return the list of saved {@link RecipeIngredient} objects with their generated identifiers.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided list is null, empty, or contains invalid entries.
     */
    public List<RecipeIngredient> replaceAllForRecipe(List<RecipeIngredient> ingredients, long recipeId)
    throws DAOException, IllegalArgumentException {
        Connection conn = null;
        try {
            conn = recipeIngredientDAO.getConnection(null);
            conn.setAutoCommit(false);

            recipeIngredientDAO.deleteByRecipeId(recipeId, conn);
            
            final List<RecipeIngredient> createdIngredients = (ingredients == null || ingredients.isEmpty())
                ? Collections.emptyList()
                : recipeIngredientDAO.createAllForRecipe(ingredients, recipeId, conn);

            conn.commit();
            LOG.info("Replaced " + createdIngredients.size() + " ingredients for recipe " + recipeId);
            return createdIngredients;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);  
        }
    }

    //============     DELETE     ============

    /**
     * Deletes a {@link RecipeIngredient} from the database by its identifier.
     * 
     * @param id the identifier of the {@link RecipeIngredient} to delete.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided id is not valid.
     */
    public void delete(long id)
    throws DAOException, IllegalArgumentException {
        recipeIngredientDAO.delete(id);
    }

    /**
     * Deletes all {@link RecipeIngredient} objects associated with a specific recipe.
     * 
     * @param recipeId the identifier of the recipe for which to delete ingredients.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided recipeId is not valid.
     */
    public void deleteByRecipeId(long recipeId)
    throws DAOException, IllegalArgumentException {
        deleteByRecipeId(recipeId, null);
    }

    /**
     * Deletes all {@link RecipeIngredient} objects associated with a specific recipe, using an external database connection.
     * 
     * @param recipeId the identifier of the recipe for which to delete ingredients.
     * @param externalConnection an existing database connection to use for this operation (optional).
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the provided recipeId is not valid.
     */
    public void deleteByRecipeId(long recipeId, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        recipeIngredientDAO.deleteByRecipeId(recipeId, externalConnection);
    }

    //============     INTERNAL HELPERS     ============    

    /**
     * Hydrates the given list of {@link RecipeIngredient} by fetching and setting 
     * the full {@link Ingredient} and {@link MeasurementUnit} objects based on their IDs.
     * 
     * @param recipeIngredients the list of {@link RecipeIngredient} to hydrate.
     * @param locale the locale to use for fetching ingredient and measurement unit translations.
     * @throws DAOException if there is an error while fetching the related entities from the database.
     */
    private void hydrate(List<RecipeIngredient> recipeIngredients, String locale)
    throws DAOException {
        final Set<Long> ingredientIds = new HashSet<>();
        final Set<Long> measurementUnitIds = new HashSet<>();
        
        for(RecipeIngredient recipeIngredient : recipeIngredients) {
            if (recipeIngredient.getIngredient() != null && recipeIngredient.getIngredient().getId() > 0) {
                ingredientIds.add(recipeIngredient.getIngredient().getId());
            }
            if (recipeIngredient.getUnit() != null && recipeIngredient.getUnit().getId() > 0) {
                measurementUnitIds.add(recipeIngredient.getUnit().getId());
            }
        }

        final Map<Long, Ingredient> ingredientsById = (ingredientIds.isEmpty())
            ? Collections.emptyMap()
            : ingredientRepository.findByIds(ingredientIds, locale);
    
        final Map<Long, MeasurementUnit> measurementUnitsById = (measurementUnitIds.isEmpty())
            ? Collections.emptyMap()
            : measurementUnitRepository.findByIds(measurementUnitIds, locale);

        for (RecipeIngredient recipeIngredient : recipeIngredients) {
            if (recipeIngredient.getIngredient() != null) {
                final Ingredient hydratedIngredient = ingredientsById.get(recipeIngredient.getIngredient().getId());
                if  (hydratedIngredient != null) {
                    recipeIngredient.setIngredient(hydratedIngredient);
                }
            }
            if (recipeIngredient.getUnit() != null) {
                final MeasurementUnit hydratedUnit = measurementUnitsById.get(recipeIngredient.getUnit().getId());
                if  (hydratedUnit != null) {
                    recipeIngredient.setUnit(hydratedUnit);
                }
            }

            if (recipeIngredient.getRecipe() == null) {
                recipeIngredient.setRecipe(new Recipe(0));
            }
        }
    }

}
