package es.uvigo.esei.tfg.recipes.Recipe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Set;


import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeTranslation;
import es.uvigo.esei.tfg.user.User.User;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
 * DAO class for the {@link Recipe} entities.
 */
public class RecipeDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(RecipeDAO.class.getName());

    private final static String USER_PREFIX = "user_";
    private final static String RECIPE_TRANSLATION_PREFIX = "recipe_translation_";

    //============     CREATE     ============
    
    public Recipe create(Recipe recipe)
    throws DAOException, IllegalArgumentException {
        return create(recipe, null);
    }

    /**
     * Persists a new recipe in the database. The recipe's ID will be
     * set to the generated value upon successful creation.
     * 
     * @param recipe The recipe to create. Must not be null and must have a valid user set.
     * @return The created recipe with its ID set.
     * @throws IllegalArgumentException if the recipe is null, has a null or blank title, has non-positive servings, or has a null user.
     * @throws DAOException if a database error occurs during creation.
     */
    public Recipe create(Recipe recipe, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureRecipeDataIntegrity(recipe);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "INSERT INTO recipes" +
                " (difficulty, servings," +
                " is_public, is_lunchbox, image_path, user_id, root_recipe_id, created_at)" +
                " VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";

            try (final PreparedStatement statement = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
                if (recipe.getDifficulty() != null) {
                    statement.setString(1, recipe.getDifficulty().name());
                } else {
                    statement.setNull(1, java.sql.Types.VARCHAR);
                }
                statement.setInt(2, recipe.getServings());
                statement.setBoolean(3, recipe.isPublic());
                statement.setBoolean(4, recipe.isLunchbox());
                statement.setString(5, recipe.getImagePath());
                statement.setLong(6, recipe.getUser().getId());
                if (recipe.getRootRecipeId() != null) {
                    statement.setLong(7, recipe.getRootRecipeId());
                } else {
                    statement.setNull(7, java.sql.Types.BIGINT);
                }

                if (statement.executeUpdate() == 1) {
                    try (final ResultSet result = statement.getGeneratedKeys()) { 
                        if (result.next()) {                            
                            recipe.setId(result.getLong(1));
                            recipe.setCreatedAt(java.time.LocalDateTime.now()); // Set createdAt to current time since we know it was set to NOW() in the query
                            return recipe;
                        } else {
                            LOG.log(Level.SEVERE, "Failed to retrieve generated recipe ID");
                            throw new DAOException("Failed to retrieve generated recipe ID");
                        }
                    }
                } else {
                    LOG.log(Level.SEVERE, "Failed to create recipe, no rows affected");
                    throw new DAOException("Failed to create recipe, no rows affected");
                }
            }
        
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error creating recipe: " + ex.getMessage(), ex);
            throw new DAOException("Error creating recipe", ex);
        
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     READ     ============

    /**
     * Retrieves a recipe by its ID.
     * 
     * @param id The ID of the recipe to retrieve.
     * @return The recipe with the given ID, or null if no such recipe exists.
     * @throws IllegalArgumentException if the ID is not positive.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public Recipe get(long id)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM recipes WHERE id_recipe = ?";
            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);
                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        return null; // No recipe found with the given ID
                    }
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error retrieving recipe: " + ex.getMessage(), ex);
            throw new DAOException("Error retrieving recipe", ex);
        }
    }

    /**
     * Retrieves all public recipes, ordered by creation date (newest first).
     * 
     * @return A list of all public recipes. The list will be empty if no public recipes exist.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<Recipe> getPublic()
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT r.*," +
                " u.username AS " + USER_PREFIX + "username" +
                " FROM recipes r" +
                " JOIN users u ON r.user_id = u.id_user" +
                " WHERE is_public = TRUE" +
                " ORDER BY created_at DESC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {                
                try (final ResultSet result = statement.executeQuery()) {
                    List<Recipe> recipes = new LinkedList<>();
                    while (result.next()) {
                        recipes.add(rowToEntity(result));
                    }
                    return recipes;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error retrieving public recipes: ",e);
            throw new DAOException(e);
        }
    }

    /**
     * Searches public recipes that have a translation in the criteria locale, applying every
     * optional filter of the criteria (combined with AND), ordered by creation date (newest first).
     * With no filters it returns all the public recipes translated into that locale.
     *
     * @param criteria the search filters; its locale is required.
     * @return the matching public recipes, with the translation for the criteria locale.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<Recipe> searchPublic(RecipeSearchCriteria criteria)
    throws DAOException {
        final StringBuilder query = new StringBuilder("SELECT r.*," +
            " u.username AS " + USER_PREFIX + "username," +
            " t.locale AS " + RECIPE_TRANSLATION_PREFIX + "locale," +
            " t.title AS " + RECIPE_TRANSLATION_PREFIX + "title," +
            " t.description AS " + RECIPE_TRANSLATION_PREFIX + "description" +
            " FROM recipes r" +
            " JOIN users u ON r.user_id = u.id_user" +
            " JOIN recipe_translations t ON r.id_recipe = t.recipe_id" +
            " WHERE r.is_public = TRUE AND t.locale = ?");
        final List<Object> params = new ArrayList<>();
        params.add(criteria.getLocale());

        if (criteria.getTitle() != null) {
            query.append(" AND t.title LIKE ?");
            params.add("%" + escapeLike(criteria.getTitle()) + "%");
        }

        if (!criteria.getIngredientIds().isEmpty()) {
            // Recipes that contain ALL the given ingredients
            query.append(" AND r.id_recipe IN (SELECT ri.recipe_id FROM recipe_ingredients ri" +
                " WHERE ri.ingredient_id IN (" + placeholders(criteria.getIngredientIds().size()) + ")" +
                " GROUP BY ri.recipe_id HAVING COUNT(DISTINCT ri.ingredient_id) = ?)");
            params.addAll(criteria.getIngredientIds());
            params.add(criteria.getIngredientIds().size());
        }

        if (!criteria.getExcludedAllergenCodes().isEmpty()) {
            // Recipes where NO ingredient has any of the given allergens
            query.append(" AND NOT EXISTS (SELECT 1 FROM recipe_ingredients ri" +
                " JOIN ingredient_allergens ia ON ri.ingredient_id = ia.ingredient_id" +
                " JOIN allergens a ON ia.allergen_id = a.id_allergen" +
                " WHERE ri.recipe_id = r.id_recipe" +
                " AND a.code IN (" + placeholders(criteria.getExcludedAllergenCodes().size()) + "))");
            params.addAll(criteria.getExcludedAllergenCodes());
        }

        if (criteria.getMaxTotalMinutes() != null) {
            // Total time is derived from the steps (same as RecipeStepDAO#sumDurationByRecipeIds)
            query.append(" AND (SELECT COALESCE(SUM(s.duration_minutes), 0) FROM recipe_steps s" +
                " WHERE s.recipe_id = r.id_recipe) <= ?");
            params.add(criteria.getMaxTotalMinutes());
        }

        if (!criteria.getDifficulties().isEmpty()) {
            query.append(" AND r.difficulty IN (" + placeholders(criteria.getDifficulties().size()) + ")");
            params.addAll(criteria.getDifficulties());
        }

        if (criteria.isLunchboxOnly()) {
            query.append(" AND r.is_lunchbox = TRUE");
        }

        query.append(" ORDER BY r.created_at DESC");

        try (final Connection conn = this.getConnection(null)) {
            try (final PreparedStatement statement = conn.prepareStatement(query.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    statement.setObject(i + 1, params.get(i));
                }

                try (final ResultSet result = statement.executeQuery()) {
                    List<Recipe> recipes = new LinkedList<>();
                    while (result.next()) {
                        recipes.add(rowToEntity(result));
                    }
                    return recipes;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error searching public recipes with " + criteria + ": ", e);
            throw new DAOException(e);
        }
    }

    private static String placeholders(int count) {
        return String.join(", ", Collections.nCopies(count, "?"));
    }

    /** Escapes the LIKE wildcards so a title containing '%' or '_' is matched literally. */
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /**
     * Retrieves all recipes created by a specific user, ordered by creation date (newest first).
     * 
     * @param userId The ID of the user whose recipes to retrieve.
     * @return A list of recipes created by the specified user. The list will be empty if the user has not created any recipes.
     * @throws IllegalArgumentException if the user ID is not positive.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<Recipe> getByUserId(long userId) 
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT r.*," +
                " u.username AS " + USER_PREFIX + "username" +
                " FROM recipes r" +
                " JOIN users u ON r.user_id = u.id_user" +
                " WHERE user_id=?" +
                " ORDER BY created_at DESC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, userId);

                try (final ResultSet result = statement.executeQuery()) {
                    List<Recipe> recipes = new LinkedList<>();
                    while (result.next()) {
                        recipes.add(rowToEntity(result));
                    }
                    return recipes;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error retrieving recipes by user ID: ",e);
            throw new DAOException(e);
        }
    }

    /**
     * Retrieves the recipes with the given IDs, with the author's username, in no particular order.
     * IDs that do not exist are ignored.
     *
     * @param ids The IDs of the recipes to retrieve.
     * @return The recipes found. The list will be empty if ids is empty or none exists.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<Recipe> getByIds(Collection<Long> ids)
    throws DAOException {
        if (ids == null || ids.isEmpty()) {
            return new LinkedList<>();
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT r.*," +
                " u.username AS " + USER_PREFIX + "username" +
                " FROM recipes r" +
                " JOIN users u ON r.user_id = u.id_user" +
                " WHERE r.id_recipe IN (" + placeholders(ids.size()) + ")";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                int index = 1;
                for (Long id : ids) {
                    statement.setLong(index++, id);
                }

                try (final ResultSet result = statement.executeQuery()) {
                    List<Recipe> recipes = new LinkedList<>();
                    while (result.next()) {
                        recipes.add(rowToEntity(result));
                    }
                    return recipes;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error retrieving recipes by IDs: ", e);
            throw new DAOException(e);
        }
    }

    //============     UPDATE     ============

    public void update(Recipe recipe)
    throws DAOException, IllegalArgumentException {
        update(recipe, null);
    }

    /**
     * Updates an existing recipe in the database. The recipe is identified by its ID.
     * 
     * @param recipe The recipe to update. Must not be null, must have a valid ID, and must have a valid user set.
     * @throws IllegalArgumentException if the recipe is null, has a non-positive ID, has a null or blank title, has non-positive servings, or has a null user.
     * @throws DAOException if a database error occurs during the update or if no recipe with the given ID exists.
     */
    public void update(Recipe recipe, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureRecipeDataIntegrity(recipe);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "UPDATE recipes SET" +
                " difficulty=?, servings=?, is_public=?, is_lunchbox=?," +
                " image_path=?, root_recipe_id=?, updated_at=NOW()" +
                " WHERE id_recipe=?";

                try (final PreparedStatement statement = conn.prepareStatement(query)) {
                if (recipe.getDifficulty() != null) {
                    statement.setString(1, recipe.getDifficulty().name());
                } else {
                    statement.setNull(1, java.sql.Types.VARCHAR);
                }
                statement.setInt(2, recipe.getServings());
                statement.setBoolean(3, recipe.isPublic());
                statement.setBoolean(4, recipe.isLunchbox());
                statement.setString(5, recipe.getImagePath());
                if (recipe.getRootRecipeId() != null) {
                    statement.setLong(6, recipe.getRootRecipeId());
                } else {
                    statement.setNull(6, java.sql.Types.BIGINT);
                }
                statement.setLong(7, recipe.getId());

                if (statement.executeUpdate() == 0) {
                    LOG.log(Level.SEVERE, "No recipe found with ID: " + recipe.getId());
                    throw new IllegalArgumentException("No recipe found with ID: " + recipe.getId());
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error updating recipe: " + ex.getMessage(), ex);
            throw new DAOException("Error updating recipe", ex);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    /**
     * Updates the visibility of a recipe (public or private).
     * 
     * @param recipeId The ID of the recipe to update.
     * @param isPublic The new visibility status of the recipe.
     * @throws IllegalArgumentException if no recipe with the given ID exists.
     * @throws DAOException if a database error occurs during the update.
     */
    public void updateVisibility(long recipeId, boolean isPublic)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "UPDATE recipes SET is_public=?, updated_at=NOW() WHERE id_recipe=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setBoolean(1, isPublic);
                statement.setLong(2, recipeId);

                if (statement.executeUpdate() == 0) {
                    LOG.log(Level.SEVERE, "No recipe found with ID: " + recipeId);
                    throw new IllegalArgumentException("No recipe found with ID: " + recipeId);
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error updating recipe visibility: " + ex.getMessage(), ex);
            throw new DAOException("Error updating recipe visibility", ex);
        }
    }

    //============     DELETE     ============

    public void delete(long id)
    throws DAOException, IllegalArgumentException {
        delete(id, null);
    }

    /**
     * Deletes a recipe from the database by its ID.
     * 
     * @param id The ID of the recipe to delete.
     * @throws IllegalArgumentException if no recipe with the given ID exists.
     * @throws DAOException if a database error occurs during deletion.
     */
    public void delete(long id, Connection eternalConnection)
    throws DAOException, IllegalArgumentException {
        boolean isExternalConnection = isExternalConnection(eternalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(eternalConnection);

            final String query = "DELETE FROM recipes WHERE id_recipe=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);
            
                if (statement.executeUpdate() == 0) {
                    LOG.log(Level.SEVERE, "No recipe found with ID: " + id);
                    throw new IllegalArgumentException("No recipe found with ID: " + id);
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error deleting recipe: " + ex.getMessage(), ex);
            throw new DAOException("Error deleting recipe", ex);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     OTHER METHODS     ============
    
    /**
     * Checks if a given user is the owner of a specific recipe.
     * 
     * @param recipeId The ID of the recipe to check.
     * @param userId The ID of the user to check ownership for.
     * @return true if the user is the owner of the recipe, false otherwise.
     * @throws DAOException if a database error occurs during the check.
     */
    public boolean isOwner(long recipeId, long userId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT COUNT(*) FROM recipes WHERE id_recipe=? AND user_id=?";
            
            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, recipeId);
                statement.setLong(2, userId);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return result.getInt(1) > 0;
                    } else {
                        return false; // Should never happen, but just in case
                    }
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error checking recipe ownership: " + ex.getMessage(), ex);
            throw new DAOException("Error checking recipe ownership", ex);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a ResultSet row into a Recipe entity. This method assumes that the ResultSet is already
     * positioned at the correct row and that all necessary columns are present.
     * 
     * @param result The ResultSet containing the recipe data.
     * @return A Recipe entity populated with the data from the ResultSet.
     * @throws SQLException if an error occurs while accessing the ResultSet.
     */
    private Recipe rowToEntity(ResultSet result) throws SQLException {
        Set<String> columnNames = this.getColumnNames(result);

        Recipe recipe = new Recipe();
        recipe.setId(result.getLong("id_recipe"));
        recipe.setServings(result.getInt("servings"));
        
        String difficultyStr = result.getString("difficulty");
        if (difficultyStr != null) {
            recipe.setDifficulty(Recipe.Difficulty.valueOf(difficultyStr));
        }
        
        recipe.setPublic(result.getBoolean("is_public"));
        recipe.setLunchbox(result.getBoolean("is_lunchbox"));
        recipe.setImagePath(result.getString("image_path"));

        recipe.setUser(extractUser(result, columnNames));

        RecipeTranslation translation = extractTranslation(result, columnNames);
        if (translation != null) {
            recipe.getTranslations().add(translation);
        }

        if (columnNames.contains("root_recipe_id")) {
            recipe.setRootRecipeId(result.getLong("root_recipe_id"));
        }

        if (columnNames.contains("created_at")) {
            Timestamp createdAt = result.getTimestamp("created_at");
            if (createdAt != null) {
                recipe.setCreatedAt(createdAt.toLocalDateTime());
            }
        }

        if (columnNames.contains("updated_at")) {
            Timestamp updatedAt = result.getTimestamp("updated_at");
            if (updatedAt != null) {
                recipe.setUpdatedAt(updatedAt.toLocalDateTime());
            }
        }
        return recipe;
    }

    private User extractUser(ResultSet result, Set<String> columnNames)
    throws SQLException {

        // 'user_id' column is mandatory
        User user = new User(result.getLong("user_id"));

        if (columnNames.contains(USER_PREFIX + "username")) {
            user.setUsername(result.getString(USER_PREFIX + "username"));
        }

        // Additional user fields can be extracted here if needed

        return user;
    }

    private RecipeTranslation extractTranslation(ResultSet result, Set<String> columnNames) 
    throws SQLException {
        if (!columnNames.contains(RECIPE_TRANSLATION_PREFIX + "locale")) {
            return null; // No translation data in this result set
        }

        RecipeTranslation translation = new RecipeTranslation();
        translation.setRecipeId(result.getLong("id_recipe"));
        translation.setLocale(result.getString(RECIPE_TRANSLATION_PREFIX + "locale"));

        if (columnNames.contains(RECIPE_TRANSLATION_PREFIX + "title")) {
            translation.setTitle(result.getString(RECIPE_TRANSLATION_PREFIX + "title"));
        }

        if (columnNames.contains(RECIPE_TRANSLATION_PREFIX + "description")) {
            translation.setDescription(result.getString(RECIPE_TRANSLATION_PREFIX + "description"));
        }
        return translation;
    }

    /**
     * Validates the integrity of a Recipe object before it is created or updated in the database.
     * This method checks that the recipe is not null, has a non-null and non-blank title, 
     * has positive servings, and has an associated user.
     * 
     * @param recipe The recipe to validate.
     * @throws IllegalArgumentException if any of the integrity checks fail.
     */
    private void ensureRecipeDataIntegrity(Recipe recipe)
    throws IllegalArgumentException {
        if (recipe == null) {
            throw new IllegalArgumentException("Recipe cannot be null");
        }
        if (recipe.getServings() <= 0) {
            throw new IllegalArgumentException("Recipe servings must be greater than zero");
        }
        if (recipe.getUser() == null) {
            throw new IllegalArgumentException("Recipe must have an associated user");
        }
    }

}
