package es.uvigo.esei.tfg.catalog.IngredientCategory;

import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.StringJoiner;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
 * DAO class for the {@link IngredientCategory} entities.
 * Ingredient categories are used to classify the ingredients in the system, 
 * and can be assigned to ingredients to group them by type or other criteria.
 */
public class IngredientCategoryDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(IngredientCategoryDAO.class.getName());

	//============     CREATE     ============

    public IngredientCategory create(IngredientCategory category)
    throws DAOException, IllegalArgumentException {
        return create(category, null);
    }

    /**
     * Persists a new ingredient category in the system. An identifier will be assigned
     * automatically to the new category.
     * 
     * @param category the IngredientCategory entity containing the information of the new category to be persisted.
     *                 The id field will be ignored, as it will be generated automatically.
     * @param conn an optional Connection to use for the operation. If {@code null}, a new connection will be obtained
     * @return a {@link IngredientCategory} entity representing the persisted category, including the generated identifier.
     * @throws DAOException if an error happens while persisting the new category.
     * @throws IllegalArgumentException if any of the required fields of the category is null or invalid.
     */
    public IngredientCategory create(IngredientCategory category, Connection externalConnection) 
    throws DAOException, IllegalArgumentException {
        ensureIngredientCategoryDataIntegrity(category);

        final boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        try {
            conn = this.getConnection(externalConnection);

            final String query = "INSERT INTO ingredient_categories" +
                " ()" +
                " VALUES ()";

            try (final PreparedStatement statement = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {

                if (statement.executeUpdate() == 1) {
                    try (final ResultSet resultKeys = statement.getGeneratedKeys()) {
                        if (resultKeys.next()) {
                            category.setId(resultKeys.getLong(1));
                            return category;
                        } else {
                            LOG.log(Level.SEVERE, "Error retrieving generated ID for ingredient category");
                            throw new DAOException("Error retrieving generated ID for ingredient category");
                        }
                    }
                } else {
                    LOG.log(Level.SEVERE, "Error creating ingredient category: no rows affected");
                    throw new DAOException("Error creating ingredient category: no rows affected");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error creating ingredient category", e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     READ     ============

    /**
     * Returns an ingredient category stored in the system.
     * 
     * @param id the identifier of the ingredient category to retrieve.
     * @return a {@link IngredientCategory} entity representing the retrieved category.
     * @throws DAOException if an error happens while retrieving the category.
     * @throws IllegalArgumentException if the provided identifier does not correspond to any existing category.
     */
    public IngredientCategory get(long id)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM ingredient_categories WHERE id_ingredient_category=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        throw new IllegalArgumentException("Invalid id");
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting an ingredient category", e);
            throw new DAOException(e);
        }
    }

    /**
     * Batch-retrieves ingredient categories by a set of ids. Designed to support repository
     * batch hydration and avoid N+1 queries when loading many categories at once.
     *
     * @param ids the ids of the categories to fetch. If {@code null} or empty, returns an empty list.
     * @return the categories whose id matches any of the provided ids.
     * @throws DAOException if an error happens while retrieving the categories.
     */
    public List<IngredientCategory> getByIds(Collection<Long> ids)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedList<>();

        final StringJoiner placeholders = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < ids.size(); i++) {
            placeholders.add("?");
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM ingredient_categories " +
                " WHERE id_ingredient_category IN" + placeholders.toString();

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                int index = 1;
                for (Long id : ids) {
                    statement.setLong(index++, id);
                }

                try (final ResultSet result = statement.executeQuery()) {
                    final List<IngredientCategory> categories = new LinkedList<>();
                    while (result.next()) {
                        categories.add(rowToEntity(result));
                    }
                    return categories;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting ingredient categories by ids", e);
            throw new DAOException(e);
        }
    }

    /**
     * Returns a list of all ingredient categories stored in the system.
     * 
     * @return a list of {@link IngredientCategory} entities representing all the categories stored in the system.
     * @throws DAOException if an error happens while retrieving the categories.
     */
    public List<IngredientCategory> list()
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM ingredient_categories ORDER BY id_ingredient_category ASC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                try (final ResultSet result = statement.executeQuery()) {
                    final List<IngredientCategory> categories = new LinkedList<>();
                    while (result.next()) {
                        categories.add(rowToEntity(result));
                    }
                    return categories;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listing ingredient categories", e);
            throw new DAOException(e);
        }
    }

    //============     UPDATE     ============


    //============     DELETE     ============

    /**
    * Deletes an ingredient category from the system.
    * 
    * @param id the identifier of the ingredient category to delete.
    * @throws DAOException if an error happens while deleting the category.
    * @throws IllegalArgumentException if the provided identifier does not correspond to any existing category.
    */
    public void delete(long id) 
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM ingredient_categories WHERE id_ingredient_category=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No ingredient category found with the provided id");
                }                
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error deleting ingredient category", e);
            throw new DAOException(e);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a ResultSet row into an IngredientCategory entity.
     * 
     * @param result the ResultSet containing the data of the ingredient category.
     * @return an IngredientCategory entity representing the data in the ResultSet row.
     * @throws SQLException if an error happens while accessing the ResultSet data.
     */
    private IngredientCategory rowToEntity(ResultSet result)
    throws SQLException {
        return new IngredientCategory(
            result.getLong("id_ingredient_category")
        );
    }

    /**
     * Ensures the integrity of the data for an ingredient category.
     * 
     * @param category the IngredientCategory entity to validate.
     * @throws IllegalArgumentException if any of the required fields of the category is null or invalid.
     */
    private void ensureIngredientCategoryDataIntegrity(IngredientCategory category)
    throws IllegalArgumentException {
        if (category == null) {
            throw new IllegalArgumentException("Ingredient category can't be null");
        }
    }

    
}
