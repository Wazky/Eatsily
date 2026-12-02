package es.uvigo.esei.tfg.catalog.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientTranslation;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
 * DAO class for the {@link Ingredient} entities.
 */
public class IngredientDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(IngredientDAO.class.getName());

    private final static String INGREDIENT_CATEGORY_PREFIX = "ingredient_category_";
    private final static String INGREDIENT_TRANSLATION_PREFIX = "ingredient_translation_";

	//============     CREATE     ============

    public Ingredient create(Ingredient ingredient)
    throws DAOException, IllegalArgumentException {
        return create(ingredient, null);
    }

    /**
     * Persists a new ingredient in the system. An identifier will be assigned
     * automatically to the new ingredient.
     * 
     * @param ingredient the ingredient to create. Can't be {@code null}.
     * @param externalConnection an optional external connection to use for the database operation.
     * @return a {@link Ingredient} entity representing the persisted ingredient.
     * @throws DAOException if an error happens while persisting the new ingredient.
     * @throws IllegalArgumentException if the ingredient is {@code null} or has invalid data.
     */
    public Ingredient create(Ingredient ingredient, Connection externalConnection) 
    throws DAOException, IllegalArgumentException {
        ensureIngredientDataIntegrity(ingredient);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        try {
            conn = this.getConnection(externalConnection);

            final String query = "INSERT INTO ingredients" +
                " (category_id)" +
                " VALUES (?)";
            
            try (final PreparedStatement statement = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
                if (ingredient.getCategory() != null) {
                    statement.setLong(1, ingredient.getCategory().getId());
                } else {
                    statement.setNull(1, Types.BIGINT);
                }

                if (statement.executeUpdate() == 1) {
                    try (final ResultSet result = statement.getGeneratedKeys()) {
                        if (result.next()) {
                            ingredient.setId(result.getLong(1));
                            return ingredient;
                        } else {
                            LOG.log(Level.SEVERE, "Error creating an ingredient: no ID obtained");
                            throw new DAOException("Error creating an ingredient: no ID obtained");
                        }
                    }
                } else {
                    LOG.log(Level.SEVERE, "Error creating an ingredient: no rows affected");
                    throw new DAOException("Error creating an ingredient: no rows affected");
                }               
            }    
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error creating an ingredient: " + e);
            throw new DAOException(e);

        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     READ     ============

    /**
     * Retrieves an ingredient by its identifier.
     * 
     * @param id the identifier of the ingredient to retrieve.
     * @return a {@link Ingredient} entity representing the retrieved ingredient.
     * @throws DAOException if an error happens while retrieving the ingredient.
     * @throws IllegalArgumentException if no ingredient exists with the provided identifier.
     */
    public Ingredient get(long id)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT i.*" +
                " FROM ingredients i" +
                " WHERE i.id_ingredient=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        throw new IllegalArgumentException("No ingredient found with the provided id");
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting an ingredient", e);
            throw new DAOException(e);
        }
    }
    
    /**
     * Retrieves all the ingredients persisted in the system.
     * 
     * @return a list of {@link Ingredient} entities representing all the ingredients persisted in the system. The list will be empty if no ingredient is persisted.
     * @throws DAOException if an error happens while retrieving the ingredients.
     */
    public List<Ingredient> list()
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT i.*" +
                " FROM ingredients i "; 

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                try (final ResultSet result = statement.executeQuery()) {
                    final List<Ingredient> ingredients = new LinkedList<>();  
                    while (result.next()) {
                        ingredients.add(rowToEntity(result));
                    }
                    return ingredients;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting ingredients", e);
            throw new DAOException(e);
        }
    }

    /**
     * Batch-retrieves ingredients by a set of ids. The {@code locale} parameter is currently
     * reserved (the repository batch-loads translations via {@link IngredientTranslationDAO}
     * after this call) so the method ignores it; keeping it in the signature matches the
     * repository's contract and leaves the door open for an eventual JOIN-based fast path.
     *
     * @param ids the ids of the ingredients to fetch.
     * @param locale reserved; may be {@code null}.
     * @return ingredients matching the provided ids. Their category is a stub (id only) and
     *         their translations come empty — the repository fills them.
     * @throws DAOException if a database error occurs.
     */
    public List<Ingredient> getByIds(Collection<Long> ids, String locale)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedList<>();

        final StringJoiner placeholders = new StringJoiner(",", "(", ")");
        for (int i = 0; i < ids.size(); i++) placeholders.add("?");

        final String query = "SELECT * FROM ingredients" +
            " WHERE id_ingredient IN " + placeholders.toString();

        try (final Connection conn = this.getConnection(null);
            final PreparedStatement statement = conn.prepareStatement(query)) {

            int index = 1;
            for (Long id : ids) statement.setLong(index++, id);

            try (final ResultSet result = statement.executeQuery()) {
                final List<Ingredient> ingredients = new LinkedList<>();
                while (result.next()) ingredients.add(rowToEntity(result));
                return ingredients;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error batch-fetching ingredients", e);
            throw new DAOException(e);
        }
    }    

    //============     UPDATE     ============

    public void update(Ingredient ingredient)
    throws DAOException, IllegalArgumentException {
        update(ingredient, null);
    }

    /**
     * Modifies an ingredient previously persisted in the system. The ingredient will be
     * retrieved by the provided id and its current name and category will be updated
     * with the values of the provided ingredient.
     * 
     * @param ingredient the ingredient with the updated data. Can't be {@code null}.
     * The ingredient must have a valid id corresponding to a persisted ingredient, and valid name and category data.
     * @throws DAOException if an error happens while updating the ingredient.
     * @throws IllegalArgumentException if the ingredient is {@code null}, has invalid data, or if no persisted ingredient exists with the provided id.
     */
    public void update(Ingredient ingredient, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureIngredientDataIntegrity(ingredient);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        
        try {
            conn = this.getConnection(externalConnection);

            final String query = "UPDATE ingredients SET" +
                " category_id=?" +
                " WHERE id_ingredient=?";
            
            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                if (ingredient.getCategory() != null) {
                    statement.setLong(1, ingredient.getCategory().getId());
                } else {
                    statement.setNull(1, Types.BIGINT);
                }
                statement.setLong(2, ingredient.getId());

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No ingredient found with the provided id");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error updating an ingredient", e);
            throw new DAOException(e);
        
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     DELETE     ============

    /**
     * Removes a persisted ingredient from the system.
     * 
     * @param id the identifier of the ingredient to remove.
     * @throws DAOException if an error happens while deleting the ingredient.
     * @throws IllegalArgumentException if no ingredient exists with the provided identifier.
     */
    public void delete(long id)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM ingredients WHERE id_ingredient=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No ingredient found with the provided id");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error deleting an ingredient", e);
            throw new DAOException(e);
        }
    }

    //============     JOIN QUERIES     ============

    public Ingredient getByName(String name, String locale)
    throws DAOException, IllegalArgumentException {
        if (name == null || name.trim().isEmpty() || locale == null || locale.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingredient name and locale cannot be null or blank");
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT i.*, " +
                " it.locale AS " + INGREDIENT_TRANSLATION_PREFIX + "locale, " +
                " it.name AS " + INGREDIENT_TRANSLATION_PREFIX + "name " +
                " FROM ingredients i " +
                " JOIN ingredient_translations it ON i.id_ingredient = it.ingredient_id " +
                " WHERE it.name = ? " +
                "  AND it.locale = ? " +
                " LIMIT 1"; 

                try (final PreparedStatement statement = conn.prepareStatement(query)) {
                    statement.setString(1, name);
                    statement.setString(2, locale);

                    try (final ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            return rowToEntity(result);                                                                              
                        } else {
                            throw new IllegalArgumentException("No ingredient found with the provided name and locale");
                        }
                    }
                }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting an ingredient by name and locale", e);
            throw new DAOException(e);
        }
    }

    public List<Ingredient> searchByNameAndLocale(String pattern, String locale, int limit)
    throws DAOException, IllegalArgumentException {
        if (pattern == null || pattern.trim().isEmpty() || locale == null || locale.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingredient name pattern and locale cannot be null or blank");
        }
        if (limit < 0) {
            throw new IllegalArgumentException("Limit cannot be negative");
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT i.*, " +
                " it.locale AS " + INGREDIENT_TRANSLATION_PREFIX + "locale, " +
                " it.name AS " + INGREDIENT_TRANSLATION_PREFIX + "name " +
                " FROM ingredients i " +
                " JOIN ingredient_translations it ON i.id_ingredient = it.ingredient_id " +
                " WHERE it.name LIKE ? " +
                " AND it.locale = ? " +
                " ORDER BY it.name ASC " +
                ((limit >= 0) ? " LIMIT ? " : "");
            
            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, "%" + pattern + "%");
                statement.setString(2, locale);
                if (limit >= 0) {
                    statement.setInt(3, limit);
                }

                try (final ResultSet result = statement.executeQuery()) {
                    final List<Ingredient> ingredients = new LinkedList<>();  
                    while (result.next()) {
                        ingredients.add(rowToEntity(result));
                    }
                    return ingredients;
                } 
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error searching ingredients by name pattern and locale", e);
            throw new DAOException(e);
        }
    }


    //============     AUXILIARY METHODS     ============
    
    /**
     * Converts a ResultSet row into an Ingredient entity.
     * 
     * @param result the ResultSet containing the data of the ingredient.
     * @return an Ingredient entity representing the data in the ResultSet row.
     * @throws SQLException if an error happens while accessing the ResultSet data.
     */
    private Ingredient rowToEntity(ResultSet result)
    throws SQLException {
        Set<String> columnNames = this.getColumnNames(result);
        
        Ingredient ingredient = new Ingredient(
            result.getLong("id_ingredient")           
        );

        ingredient.setCategory(extractIngredientCategory(result, columnNames));
        ingredient.setTranslations(extractIngredientTranslations(result, columnNames));

        return ingredient;
    }

    /**
     * Extracts an IngredientCategory entity from the ResultSet if the category_id column is present and not null.
     * 
     * @param result the ResultSet containing the data of the ingredient and its category.
     * @param columnNames the set of column names present in the ResultSet.
     * @return an IngredientCategory entity representing the category of the ingredient, or {@code null} if the category_id column is not present or is null.
     * @throws SQLException if an error happens while accessing the ResultSet data.
     */
    private IngredientCategory extractIngredientCategory(ResultSet result, Set<String> columnNames)
    throws SQLException {
        // Check if the category_id column is present and not null
        if (!columnNames.contains("category_id") || result.wasNull()) {
            return null; 
        } 

        IngredientCategory category = new IngredientCategory(result.getLong("category_id"));
        
        return category;
    }

    private List<IngredientTranslation> extractIngredientTranslations(ResultSet result, Set<String> columnNames)
    throws SQLException {
        // Check if the translation columns are present and not null
        if (!columnNames.contains(INGREDIENT_TRANSLATION_PREFIX + "locale") || result.wasNull() ||
            !columnNames.contains(INGREDIENT_TRANSLATION_PREFIX + "name") || result.wasNull()) {
            return Collections.emptyList();
        }

        IngredientTranslation translation = new IngredientTranslation(
            result.getLong("id_ingredient"),
            result.getString(INGREDIENT_TRANSLATION_PREFIX + "locale"),
            result.getString(INGREDIENT_TRANSLATION_PREFIX + "name")
        );
        return Collections.singletonList(translation);
    }

    /**
     * Ensures the integrity of the data for an ingredient.
     * 
     * @param ingredient the Ingredient entity to validate.
     * @throws IllegalArgumentException if any of the required fields of the ingredient is null or invalid.
     */
    private void ensureIngredientDataIntegrity(Ingredient ingredient) throws IllegalArgumentException {
        if (ingredient == null) {
            throw new IllegalArgumentException("Ingredient cannot be null");
        }
    }
    
}
