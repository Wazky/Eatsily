package es.uvigo.esei.tfg.catalog.IngredientCategory;

import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.StringJoiner;

import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryTranslation;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
    * DAO class for the {@link IngredientCategoryTranslation} entities.
    * Ingredient category translations are used to store the name and description of ingredient categories in different languages.
    * Each translation is associated with a specific ingredient category and locale, and contains the translated name and description of the category.
    */
public class IngredientCategoryTranslationDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(IngredientCategoryTranslationDAO.class.getName());

    //===========     CREATE     ============

    /**
     * Persists a new ingredient category translation in the system. The category and locale of the translation
     * must be specified, and they will be used as the identifier of the new translation. If a translation for the same
     * category and locale already exists, an exception will be thrown.
     * 
     * @param translation the IngredientCategoryTranslation entity containing the information of the new translation to be persisted.
     *                    The categoryId and locale fields must be set, as they will be used as the identifier of the new translation.
     * @return a {@link IngredientCategoryTranslation} entity representing the persisted translation.
     * @throws DAOException if an error happens while persisting the new translation, or if a translation with the same category and locale already exists.
     * @throws IllegalArgumentException if any of the required fields of the translation is null or invalid.
     */
    public IngredientCategoryTranslation create(IngredientCategoryTranslation translation)
    throws DAOException, IllegalArgumentException {
        return create(translation, null);
    }

    /**
     * Persists a new ingredient category translation in the system. The category and locale of the translation
     * must be specified, and they will be used as the identifier of the new translation. If a translation for the same
     * category and locale already exists, an exception will be thrown.
     * 
     * @param translation the IngredientCategoryTranslation entity containing the information of the new translation to be persisted.
     *                    The categoryId and locale fields must be set, as they will be used as the identifier of the new translation.
     * @return a {@link IngredientCategoryTranslation} entity representing the persisted translation.
     * @throws DAOException if an error happens while persisting the new translation, or if a translation with the same category and locale already exists.
     * @throws IllegalArgumentException if any of the required fields of the translation is null or invalid.
     */
    public IngredientCategoryTranslation create(IngredientCategoryTranslation translation, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureIngredientCategoryTranslationDataIntegrity(translation);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        try {
            conn = this.getConnection(externalConnection);

            final String query = "INSERT INTO ingredient_category_translations" +
                " (category_id, locale, name, description)" +
                " VALUES (?, ?, ?, ?)";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, translation.getId());
                statement.setString(2, translation.getLocale());
                statement.setString(3, translation.getName());
                statement.setString(4, translation.getDescription());

                if (statement.executeUpdate() == 1) {
                    return translation;
                } else {
                    LOG.log(Level.SEVERE, "Error creating ingredient category translation: no rows affected");
                    throw new DAOException("Error creating ingredient category translation: no rows affected");
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error creating ingredient category translation", ex);
            throw new DAOException("Error creating ingredient category translation", ex);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //===========     READ     ============
    
    /**
     * Retrieves an ingredient category translation by its category ID and locale.
     *
     * @param categoryId the ID of the ingredient category
     * @param locale the locale of the translation
     * @return the IngredientCategoryTranslation entity if found
     * @throws DAOException if an error happens while reading the translation
     */
    public IngredientCategoryTranslation getByIdAndLocale(long categoryId, String locale)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM ingredient_category_translations" +
                " WHERE category_id = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, categoryId);
                statement.setString(2, locale);

                try (final ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return rowToEntity(resultSet);
                    } else {
                        throw new DAOException("Ingredient category translation not found");
                    }
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error reading ingredient category translation", ex);
            throw new DAOException("Error reading ingredient category translation", ex);
        }
    }

    /**
     * Retrieves all translations for a given ingredient category.
     *
     * @param categortdId the ID of the ingredient category
     * @return a list of IngredientCategoryTranslation entities representing the translations of the specified category.
     * @throws DAOException if an error happens while reading the translations.
     */
    public List<IngredientCategoryTranslation> getByCategoryId(long categortdId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM ingredient_category_translations" +
                " WHERE category_id = ?";
            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, categortdId);

                try (final ResultSet resultSet = statement.executeQuery()) {
                    List<IngredientCategoryTranslation> translations = new LinkedList<>();
                    while (resultSet.next()) {
                        translations.add(rowToEntity(resultSet));
                    }
                    return translations;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error reading ingredient category translations", e);
            throw new DAOException("Error reading ingredient category translations", e);
        }
    }

    public List<IngredientCategoryTranslation> getByCategoryIds(Collection<Long> categoryIds, String locale)
    throws DAOException {
        if (categoryIds == null || categoryIds.isEmpty()) return Collections.emptyList();

        final StringJoiner placeholders = new StringJoiner(",","(",")");
        for (int i = 0; i < categoryIds.size(); i++) {
            placeholders.add("?");
        }

        final StringBuilder query = new StringBuilder("SELECT * FROM ingredient_category_translations")
            .append(" WHERE category_id IN ")
            .append(placeholders);
        
        if (locale != null) query.append(" AND locale = ?");

        try (final Connection conn = this.getConnection(null);
            final PreparedStatement statement = conn.prepareStatement(query.toString())) {
            
            int index = 1;
            for (long id : categoryIds) {
                statement.setLong(index++, id);
            }
            if (locale != null) statement.setString(index, locale);

            try (final ResultSet resultSet = statement.executeQuery()) {
                final List<IngredientCategoryTranslation> translations = new LinkedList<>();
                while (resultSet.next()) {
                    translations.add(rowToEntity(resultSet));
                }
                return translations;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error reading ingredient category translations", e);
            throw new DAOException("Error reading ingredient category translations", e);
        }
    }

    //===========     UPDATE     ============

    
    /**
     * Updates an existing ingredient translation in the database.
     * 
     * @param translation the ingredient translation to update. Can't be {@code null}. The ingredient id and locale of the provided translation must correspond to an existing ingredient translation in the database.
     * @throws DAOException if an error occurs while accessing the database.
     * @throws IllegalArgumentException if the provided ingredient translation is {@code null}, if any of its required fields are {@code null} or empty, or if no ingredient translation exists with the provided ingredient id and locale.
     */
    public void update(IngredientCategoryTranslation translation)
    throws DAOException, IllegalArgumentException {
        update(translation, null);
    }

    /**
     * Updates an existing ingredient translation in the database.
     * 
     * @param translation the ingredient translation to update. Can't be {@code null}. The ingredient id and locale of the provided translation must correspond to an existing ingredient translation in the database.
     * @param externalConnection an optional external connection to use for the operation. If {@code null}, a new connection will be obtained from the connection pool and closed after the operation. If not {@code null}, the provided connection will be used and not closed after the operation.
     * @throws DAOException if an error occurs while accessing the database.
     * @throws IllegalArgumentException if the provided ingredient translation is {@code null}, if any of its required fields are {@code null} or empty, or if no ingredient translation exists with the provided ingredient id and locale.
     */
    public void update(IngredientCategoryTranslation translation, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureIngredientCategoryTranslationDataIntegrity(translation);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        try {
            conn = this.getConnection(externalConnection);

            final String query = "UPDATE ingredient_category_translations" +
                " SET name = ?, description = ?" +
                " WHERE category_id = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, translation.getName());
                statement.setString(2, translation.getDescription());
                statement.setLong(3, translation.getId());
                statement.setString(4, translation.getLocale());

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Ingredient category translation not found");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error updating ingredient category translation", e);
            throw new DAOException("Error updating ingredient category translation", e);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //===========     DELETE     ============

    /**
     * Deletes an ingredient category translation.
     *
     * @param categoryId the id of the category.
     * @param locale the locale of the translation.
     * @throws DAOException if an error happens while deleting the translation.
     * @throws IllegalArgumentException if no translation exists for that category and locale.
     */    
    public void delete(long categoryId, String locale)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM ingredient_category_translations" +
                " WHERE category_id = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, categoryId);
                statement.setString(2, locale);

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Ingredient category translation not found");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error deleting ingredient category translation", e);
            throw new DAOException("Error deleting ingredient category translation", e);
        }
    }

    //===========     AUXILIARY     ============

    /**
     * Converts a ResultSet row into an IngredientCategoryTranslation entity.
     * 
     * @param result the ResultSet row to convert
     * @return the converted IngredientCategoryTranslation entity
     * @throws SQLException if an error occurs while reading the ResultSet
     */
    private IngredientCategoryTranslation rowToEntity(ResultSet result) throws SQLException {
        return new IngredientCategoryTranslation(
            result.getLong("category_id"),
            result.getString("locale"),
            result.getString("name"),
            result.getString("description")
        );
    }

    /**
     * Ensures that the provided IngredientCategoryTranslation entity has all the required fields set and valid.
     * 
     * @param translation the IngredientCategoryTranslation entity to be validated.
     * @throws IllegalArgumentException if any of the required fields is null or invalid.
     */
    private void ensureIngredientCategoryTranslationDataIntegrity(IngredientCategoryTranslation translation) 
    throws IllegalArgumentException {
        if (translation == null) {
            throw new IllegalArgumentException("Ingredient category translation cannot be null");
        }
        if (translation.getId() <= 0) {
            throw new IllegalArgumentException("Ingredient category translation must have a valid category id");
        }
        if (translation.getLocale() == null || translation.getLocale().isEmpty()) {
            throw new IllegalArgumentException("Ingredient category translation must have a valid locale");
        }
        if (translation.getName() == null || translation.getName().isEmpty()) {
            throw new IllegalArgumentException("Ingredient category translation must have a valid name");
        }
    }

}
