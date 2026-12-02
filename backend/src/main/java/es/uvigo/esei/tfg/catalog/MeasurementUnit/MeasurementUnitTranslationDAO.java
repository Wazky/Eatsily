package es.uvigo.esei.tfg.catalog.MeasurementUnit;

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
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitTranslation;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

public class MeasurementUnitTranslationDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(MeasurementUnitTranslationDAO.class.getName());

    //============     CREATE     ============

    public MeasurementUnitTranslation create(MeasurementUnitTranslation translation)
    throws DAOException, IllegalArgumentException {
        return create(translation, null);
    }

    /**
     * Persists a new measurement unit translation in the system. The unit id and locale
     * of the translation must be specified, as they form its composite primary key. If a
     * translation for the same unit and locale already exists, an exception will be thrown.
     *
     * @param translation the {@link MeasurementUnitTranslation} entity containing the information
     *                    of the new translation to be persisted. The unit id and locale fields must
     *                    be set, as they will be used as the identifier of the new translation.
     * @return the persisted {@link MeasurementUnitTranslation} entity.
     * @throws DAOException if an error happens while persisting the new translation, or if a
     *                      translation with the same unit and locale already exists.
     * @throws IllegalArgumentException if any of the required fields of the translation is null or invalid.
     */
    public  MeasurementUnitTranslation create(MeasurementUnitTranslation translation, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureMeasurementUnitTranslationDataIntegrity(translation);

        final boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        try {
            conn = this.getConnection(externalConnection);
            final String query = "INSERT INTO measurement_unit_translations " +
            " (id_measurement_unit, locale, name)" +
            " VALUES(?, ?, ?)";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, translation.getId());
                statement.setString(2, translation.getLocale());
                statement.setString(3, translation.getName());

                if (statement.executeUpdate() == 1) {
                    return translation;
                } else {
                    LOG.log(Level.SEVERE, "Failed to create the measurement unit translation in the database");
                    throw new DAOException("Failed to create the measurement unit translation in the database");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "An error occurred while creating the measurement unit translation in the database", e);
            throw new DAOException("An error occurred while creating the measurement unit translation in the database", e);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     READ     ============

    /**
     * Retrieves a measurement unit translation by its unit id and locale.
     *
     * @param unitId the identifier of the measurement unit.
     * @param locale the locale of the translation.
     * @return the {@link MeasurementUnitTranslation} entity if found.
     * @throws DAOException if an error happens while reading the translation.
     * @throws IllegalArgumentException if no translation is found for the given unit and locale.
     */
    public MeasurementUnitTranslation getByIdAndLocale(long unitId, String locale)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM measurement_unit_translations " +
                " WHERE id_measurement_unit = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, unitId);
                statement.setString(2, locale);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        throw new IllegalArgumentException("No measurement unit translation found with the provided unit id and locale");
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "An error occurred while retrieving the measurement unit translation from the database", e);
            throw new DAOException("An error occurred while retrieving the measurement unit translation from the database", e);
        }
    }

    /**
     * Retrieves all translations of a given measurement unit.
     *
     * @param unitId the identifier of the measurement unit.
     * @return a list of {@link MeasurementUnitTranslation} entities representing the translations
     *         of the specified unit.
     * @throws DAOException if an error happens while reading the translations.
     */
    public List<MeasurementUnitTranslation> getByUnitId(long unitId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM measurement_unit_translations " +
                " WHERE id_measurement_unit = ? ORDER BY locale ASC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, unitId);

                try (final ResultSet result = statement.executeQuery()) {
                    final List<MeasurementUnitTranslation> translations = new LinkedList<>();
                    while(result.next()) {
                        translations.add(rowToEntity(result));
                    }
                    return translations;
                }
            }        
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "An error occurred while retrieving the measurement unit translations from the database", e);
            throw new DAOException("An error occurred while retrieving the measurement unit translations from the database", e);
        }
    }

    /**
     * Retrieves the translations of the measurement units with the specified identifiers from the system.
     * 
     * @param unitIds a collection of identifiers of the measurement units whose translations are to be retrieved.
     * @param locale if not null or blank, only the translations with this locale will be retrieved. Otherwise, all translations for the specified units will be retrieved.
     * @return a list of {@link MeasurementUnitTranslation} entities representing the translations of the measurement units with the specified identifiers stored in the system.
     *         If no translation is found for a given unit id (and locale, if specified), that unit id will be ignored and no exception will be thrown.
     * @throws DAOException if an error happens while retrieving the translations.
     */
    public List<MeasurementUnitTranslation> getByUnitIds(Collection<Long> unitIds, String locale)
    throws DAOException {
        if (unitIds == null || unitIds.isEmpty()) return new LinkedList<>();

        final StringJoiner placeholders = new StringJoiner(",", "(", ")");
        for (int i = 0; i < unitIds.size(); i++) {
            placeholders.add("?");
        }

        String query = "SELECT * FROM measurement_unit_translations " +
            " WHERE id_measurement_unit IN " + placeholders.toString();
        
        if (locale != null && !locale.trim().isEmpty()) query += " AND locale = ?";

        try (final Connection conn = this.getConnection(null);
        final PreparedStatement statement = conn.prepareStatement(query)) {

            int index = 1;
            for(Long id: unitIds) {
                statement.setLong(index++, id);
            }
            if (locale != null && !locale.trim().isEmpty()) statement.setString(index, locale);

            try (final ResultSet result = statement.executeQuery()) {
                final List<MeasurementUnitTranslation> translations = new LinkedList<>();
                while(result.next()) {
                    translations.add(rowToEntity(result));
                }
                return translations;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "An error occurred while retrieving the measurement unit translations from the database", e);
            throw new DAOException("An error occurred while retrieving the measurement unit translations from the database", e);
        }                
    }

    //============     UPDATE     ============
    
    public void update(MeasurementUnitTranslation translation)
    throws DAOException, IllegalArgumentException {
        update(translation, null);
    }

    /**
     * Updates the information of a measurement unit translation stored in the system. The translation
     * to be updated is identified by the unit id and locale fields of the provided entity, and the
     * remaining fields will be updated with the provided values.
     *
     * @param translation a {@link MeasurementUnitTranslation} entity containing the updated information.
     * @throws DAOException if an error happens while updating the translation.
     * @throws IllegalArgumentException if any of the required fields is null or invalid, or if no
     *                                  translation is found for the provided unit id and locale.
     */
    public void update(MeasurementUnitTranslation translation, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureMeasurementUnitTranslationDataIntegrity(translation);

        final boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;
        try {
            conn = this.getConnection(externalConnection);

            final String query = "UPDATE measurement_unit_translations " + 
                " SET name = ?" +
                " WHERE id_measurement_unit = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, translation.getName());
                statement.setLong(2, translation.getId());
                statement.setString(3, translation.getLocale());

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No measurement unit translation found with the provided unit id and locale");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "An error occurred while updating the measurement unit translation in the database", e);
            throw new DAOException("An error occurred while updating the measurement unit translation in the database", e);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     DELETE     ============

    /**
     * Deletes a measurement unit translation from the system.
     *
     * @param unitId the identifier of the measurement unit.
     * @param locale the locale of the translation to be deleted.
     * @throws DAOException if an error happens while deleting the translation.
     * @throws IllegalArgumentException if no translation is found for the provided unit id and locale.
     */
    public void delete(long unitId, String locale)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM measurement_unit_translations " +
                " WHERE id_measurement_unit = ? AND locale = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, unitId);
                statement.setString(2, locale);

                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No measurement unit translation found with the provided unit id and locale");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "An error occurred while deleting the measurement unit translation from the database", e);
            throw new DAOException("An error occurred while deleting the measurement unit translation from the database", e);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a ResultSet row into a {@link MeasurementUnitTranslation} entity.
     *
     * @param result the ResultSet row to convert.
     * @return the converted {@link MeasurementUnitTranslation} entity.
     * @throws SQLException if an error occurs while reading the ResultSet.
     */
    private MeasurementUnitTranslation rowToEntity(ResultSet result)
    throws SQLException {
        return new MeasurementUnitTranslation(
            result.getLong("id_measurement_unit"),
            result.getString("locale"),
            result.getString("name")
        );
    }
    
    /**
     * Ensures that the provided {@link MeasurementUnitTranslation} entity has all the required
     * fields set and valid.
     *
     * @param translation the translation entity to validate.
     * @throws IllegalArgumentException if any of the required fields is null or invalid.
     */
    private void ensureMeasurementUnitTranslationDataIntegrity(MeasurementUnitTranslation translation)
    throws IllegalArgumentException {
        if (translation == null) {
            throw new IllegalArgumentException("Measurement unit translation cannot be null");
        }
        if (translation.getId() <= 0) {
            throw new IllegalArgumentException("Measurement unit id must be a positive number");
        }   
        if (translation.getLocale() == null || translation.getLocale().trim().isEmpty()) {
            throw new IllegalArgumentException("Measurement unit translation locale cannot be null or blank");
        }
        if (translation.getName() == null || translation.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Measurement unit translation name cannot be null or blank");
        }
    }

}
