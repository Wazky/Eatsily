package es.uvigo.esei.tfg.catalog.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientTranslation;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
 * DAO class for the {@link IngredientTranslation} entity. 
 */
public class IngredientTranslationDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(IngredientTranslationDAO.class.getName());

    //============     CREATE     ============    

    public IngredientTranslation create(IngredientTranslation translation)
    throws DAOException, IllegalArgumentException {
        return create(translation, null);
    }

    /**
     * Creates a new ingredient translation in the database.
     * 
     * @param translation the ingredient translation to create. Can't be {@code null}.
     * 
     * @return the created ingredient translation with the generated id.
     * @throws DAOException if an error occurs while accessing the database.
     * @throws IllegalArgumentException if the provided ingredient translation is {@code null}, 
     * 
     * or if any of its required fields are {@code null} or empty.
     */
    public IngredientTranslation create(IngredientTranslation translation, Connection externalConnection) 
    throws DAOException, IllegalArgumentException {
        ensureIngredientTranslationDataIntegrity(translation);
        
        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "INSERT INTO ingredient_translations" +
                " (ingredient_id, locale, name)" +
                " VALUES (?, ?, ?)";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, translation.getIngredientId());
                statement.setString(2, translation.getLocale());
                statement.setString(3, translation.getName());
                
                if (statement.executeUpdate() == 1) {
                    return translation;
                } else {
                    throw new DAOException("Failed to create ingredient translation");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error creating ingredient translation", e);
            throw new DAOException(e);
            
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     READ     ============

    /**
     * Retrieves an ingredient translation by its ingredient id and locale.
     * 
     * @param ingredientId the id of the ingredient to which the translation belongs.
     * @param locale the locale of the translation to retrieve.
     * @return a {@link IngredientTranslation} entity representing the retrieved ingredient translation.
     * @throws DAOException if an error happens while retrieving the ingredient translation.
     * @throws IllegalArgumentException if no ingredient translation exists with the provided ingredient id and locale, or if any of the parameters is invalid (e.g. null or blank locale, non-positive ingredient id).
     */
    public IngredientTranslation get(long ingredientId, String locale)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT it.*" +
                " FROM ingredient_translations it" +
                " WHERE it.ingredient_id = ? AND it.locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, ingredientId);
                statement.setString(2, locale);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        throw new IllegalArgumentException("No ingredient translation found for the provided ingredient id and locale");
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting ingredient translation by ingredient id and locale", e);
            throw new DAOException(e);
        }
    }

    /**
     * Lists all the translations of an ingredient.
     * 
     * @param ingredientId the id of the ingredient whose translations to list.
     * @return a list of {@link IngredientTranslation} entities representing the translations of the ingredient. The list will be empty if the ingredient has no translations.
     * @throws DAOException if an error happens while listing the ingredient translations.
     */
    public List<IngredientTranslation> listByIngredientId(long ingredientId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT it.*" +
                " FROM ingredient_translations it" +
                " WHERE it.ingredient_id = ?" +
                " ORDER BY it.locale ASC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, ingredientId);

                try (final ResultSet result = statement.executeQuery()) {
                    final List<IngredientTranslation> translations = new LinkedList<>();
                    while (result.next()) {
                        translations.add(rowToEntity(result));
                    }
                    return translations;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listing ingredient translations by ingredient id", e);
            throw new DAOException(e);
        }
    }

    /**
     * Batch-retrieves translations for a set of ingredient ids, optionally filtered by locale.
     * Designed to avoid N+1 queries when hydrating many ingredients at once.
     *
     * @param ingredientIds the ids of the ingredients whose translations to fetch. If {@code null}
     *                      or empty, returns an empty list.
     * @param locale optional locale filter. If {@code null}, all translations are returned.
     * @return a flat list of translations for all the provided ingredient ids.
     * @throws DAOException if a database error occurs.
     */
    public List<IngredientTranslation> listByIngredientIds(Collection<Long> ingredientIds, String locale)
    throws DAOException {
        if (ingredientIds == null || ingredientIds.isEmpty()) return new LinkedList<>();

        final StringJoiner placeholders = new StringJoiner(",", "(", ")");
        for (int i = 0; i < ingredientIds.size(); i++) placeholders.add("?");

        final StringBuilder query = new StringBuilder("SELECT it.* FROM ingredient_translations it")
            .append(" WHERE it.ingredient_id IN ").append(placeholders.toString());
        if (locale != null) query.append(" AND it.locale = ?");

        try (final Connection conn = this.getConnection(null);
            final PreparedStatement statement = conn.prepareStatement(query.toString())) {

            int index = 1;
            for (Long id : ingredientIds) statement.setLong(index++, id);
            if (locale != null) statement.setString(index, locale);

            try (final ResultSet result = statement.executeQuery()) {
                final List<IngredientTranslation> translations = new LinkedList<>();
                while (result.next()) translations.add(rowToEntity(result));
                return translations;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error batch-reading ingredient translations", e);
            throw new DAOException(e);
        }
    }

    /**
     * Lists all the ingredient translations of a given locale.
     * 
     * @param locale the locale of the ingredient translations to list. Can't be {@code null} or blank.
     * @return a list of {@link IngredientTranslation} entities representing the ingredient translations of the given locale. The list will be empty if no ingredient translation exists for the given locale.
     * @throws DAOException if an error happens while listing the ingredient translations.
     * @throws IllegalArgumentException if the provided locale is {@code null} or blank.
     */
    public List<IngredientTranslation> listByLocale(String locale)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT it.*" +
                " FROM ingredient_translations it" +
                " WHERE it.locale = ?" +
                " ORDER BY it.name ASC";
            
                try (final PreparedStatement statement = conn.prepareStatement(query)) {
                    statement.setString(1, locale);

                    try (final ResultSet result = statement.executeQuery()) {
                        final List<IngredientTranslation> translations = new LinkedList<>();
                        while (result.next()) {
                            translations.add(rowToEntity(result));
                        }
                        return translations;
                    }
                }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listing ingredient translations by locale", e);
            throw new DAOException(e);
        }
    }

    //============     UPDATE     ============

    public void update(IngredientTranslation translation)
    throws DAOException, IllegalArgumentException {
        update(translation, null);
    }

    /**
     * Updates an existing ingredient translation in the database.
     * 
     * @param translation the ingredient translation to update. Can't be {@code null}. The ingredient id and locale of the provided translation must correspond to an existing ingredient translation in the database.
     * @throws DAOException if an error occurs while accessing the database.
     * @throws IllegalArgumentException if the provided ingredient translation is {@code null}, if any of its required fields are {@code null} or empty, or if no ingredient translation exists with the provided ingredient id and locale.
     */
    public void update(IngredientTranslation translation, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureIngredientTranslationDataIntegrity(translation);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "UPDATE ingredient_translations" + 
                " SET name = ?" +
                " WHERE ingredient_id = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, translation.getName());
                statement.setLong(2, translation.getIngredientId());
                statement.setString(3, translation.getLocale());

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No ingredient translation found with the provided ingredient id and locale");                    
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error updating ingredient translation", e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     DELETE     ============

    /**
     * Deletes an ingredient translation from the database.
     * 
     * @param ingredientId the id of the ingredient to which the translation belongs.
     * @param locale the locale of the translation to delete.
     * @throws DAOException if an error happens while deleting the ingredient translation.
     * @throws IllegalArgumentException if no ingredient translation exists with the provided ingredient id and locale, or if any of the parameters is invalid (e.g. null or blank locale, non-positive ingredient id).
     */
    public void delete(long ingredientId, String locale)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM ingredient_translations WHERE ingredient_id = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, ingredientId);
                statement.setString(2, locale);

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No ingredient translation found with the provided ingredient id and locale");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error deleting ingredient translation", e);
            throw new DAOException(e);
        }
    }

    /**
     * Deletes all the translations of an ingredient from the database.
     * 
     * @param ingredientId the id of the ingredient whose translations to delete.
     * @throws DAOException if an error happens while deleting the ingredient translations.
     */
    public void deleteByIngredientId(long ingredientId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM ingredient_translations WHERE ingredient_id = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, ingredientId);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error deleting ingredient translations by ingredient id", e);
            throw new DAOException(e);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a row of the ingredient translation table into an {@link IngredientTranslation} entity.
     * 
     * @param result the {@link ResultSet} containing the data of the ingredient translation. The cursor of the result set must be positioned at the row to convert.
     * @return an {@link IngredientTranslation} entity representing the data of the current row of the result set.
     * @throws SQLException if an error happens while accessing the data of the result set.
     */
    private IngredientTranslation rowToEntity(ResultSet result)
    throws SQLException {
        return new IngredientTranslation(
            result.getLong("ingredient_id"),
            result.getString("locale"),
            result.getString("name")
        );
    }

    /**
     * Ensures that the provided ingredient translation has all the required fields with valid values. 
     * 
     * @param translation the ingredient translation to check.
     * @throws DAOException if any of the required fields of the ingredient translation is {@code null} or empty, or if the ingredient id is not a positive number.
     */
    private void ensureIngredientTranslationDataIntegrity(IngredientTranslation translation) throws DAOException {
        if (translation.getIngredientId() <= 0) {
            throw new DAOException("Ingredient id must be a positive number");
        }
        if (translation.getLocale() == null || translation.getLocale().isEmpty()) {
            throw new DAOException("Locale cannot be null or empty");
        }
        if (translation.getName() == null || translation.getName().isEmpty()) {
            throw new DAOException("Name cannot be null or empty");
        }   
    }
    
}
