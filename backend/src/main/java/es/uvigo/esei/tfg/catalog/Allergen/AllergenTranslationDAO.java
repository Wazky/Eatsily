package es.uvigo.esei.tfg.catalog.Allergen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.StringJoiner;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
 * DAO class for the {@link AllergenTranslation} entities. Allergen translations are seeded
 * directly via SQL, so this DAO is read-only.
 */
public class AllergenTranslationDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(AllergenTranslationDAO.class.getName());

    //============     READ     ============

    /**
     * Retrieves an allergen translation by its allergen id and locale.
     *
     * @param allergenId the id of the allergen the translation belongs to.
     * @param locale the locale of the translation to retrieve.
     * @return the {@link AllergenTranslation} entity for the provided allergen id and locale.
     * @throws DAOException if an error happens while retrieving the translation.
     * @throws IllegalArgumentException if no translation exists for the provided allergen id and locale.
     */
    public AllergenTranslation getByIdAndLocale(long allergenId, String locale)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM allergen_translations" +
                " WHERE allergen_id = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, allergenId);
                statement.setString(2, locale);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        throw new IllegalArgumentException("No allergen translation found for the provided allergen id and locale");
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting an allergen translation", e);
            throw new DAOException(e);
        }
    }

    /**
     * Retrieves all translations for a given allergen.
     *
     * @param allergenId the id of the allergen.
     * @return a list of {@link AllergenTranslation} entities for the given allergen.
     * @throws DAOException if an error happens while retrieving the translations.
     */
    public List<AllergenTranslation> getByAllergenId(long allergenId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM allergen_translations WHERE allergen_id = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, allergenId);

                try (final ResultSet result = statement.executeQuery()) {
                    final List<AllergenTranslation> translations = new LinkedList<>();
                    while (result.next()) {
                        translations.add(rowToEntity(result));
                    }
                    return translations;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting allergen translations", e);
            throw new DAOException(e);
        }
    }

    /**
     * Batch-retrieves translations for a set of allergens, optionally filtering by locale.
     * Designed to avoid N+1 queries when hydrating many allergens at once.
     *
     * @param allergenIds the ids of the allergens to fetch translations for. If {@code null} or empty, returns an empty list.
     * @param locale optional locale to filter the translations. If {@code null}, all translations are returned.
     * @return the matching {@link AllergenTranslation} entities.
     * @throws DAOException if an error happens while retrieving the translations.
     */
    public List<AllergenTranslation> getByAllergenIds(Collection<Long> allergenIds, String locale)
    throws DAOException {
        if (allergenIds == null || allergenIds.isEmpty()) return Collections.emptyList();

        final StringJoiner placeholders = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < allergenIds.size(); i++) {
            placeholders.add("?");
        }

        final StringBuilder query = new StringBuilder("SELECT * FROM allergen_translations")
            .append(" WHERE allergen_id IN ")
            .append(placeholders);

        if (locale != null) query.append(" AND locale = ?");

        try (final Connection conn = this.getConnection(null);
            final PreparedStatement statement = conn.prepareStatement(query.toString())) {

            int index = 1;
            for (Long id : allergenIds) {
                statement.setLong(index++, id);
            }
            if (locale != null) statement.setString(index, locale);

            try (final ResultSet result = statement.executeQuery()) {
                final List<AllergenTranslation> translations = new LinkedList<>();
                while (result.next()) {
                    translations.add(rowToEntity(result));
                }
                return translations;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting allergen translations by ids", e);
            throw new DAOException(e);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a ResultSet row into an AllergenTranslation entity.
     *
     * @param result the ResultSet containing the data of the allergen translation.
     * @return an AllergenTranslation entity representing the data in the ResultSet row.
     * @throws SQLException if an error happens while accessing the ResultSet data.
     */
    private AllergenTranslation rowToEntity(ResultSet result)
    throws SQLException {
        return new AllergenTranslation(
            result.getLong("allergen_id"),
            result.getString("locale"),
            result.getString("name")
        );
    }

}