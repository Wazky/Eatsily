package es.uvigo.esei.tfg.catalog.MeasurementUnit;

import static java.util.Objects.requireNonNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Set;

import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit.UnitType;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitTranslation;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitDAO;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitTranslationDAO;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;

/**
 * Repository for {@link MeasurementUnit} domain objects.
 *
 * <p>Coordinates {@link MeasurementUnitDAO} and {@link MeasurementUnitTranslationDAO} so that
 * a unit and its translations are exposed as a single aggregate, and persisted atomically
 * in a single transaction on save/update.</p>
 */
public class MeasurementUnitRepository extends BaseRepository {
    private static final Logger LOG = Logger.getLogger(MeasurementUnitRepository.class.getName());

    private final MeasurementUnitDAO measurementUnitDAO;
    private final MeasurementUnitTranslationDAO measurementUnitTranslationDAO;

    public MeasurementUnitRepository() {
        this(new MeasurementUnitDAO(), new MeasurementUnitTranslationDAO());
    }

    public MeasurementUnitRepository(MeasurementUnitDAO measurementUnitDAO,
        MeasurementUnitTranslationDAO measurementUnitTranslationDAO) {
        this.measurementUnitDAO = requireNonNull(measurementUnitDAO, "MeasurementUnitDAO cannot be null");
        this.measurementUnitTranslationDAO = requireNonNull(measurementUnitTranslationDAO, "MeasurementUnitTranslationDAO cannot be null");
        }

    //============     READ     ============

    /**
     * Finds a measurement unit by its id, including all its translations.
     *
     * @param id the id of the measurement unit to find.
     * @return the unit with the provided id and all its translations.
     * @throws DAOException if an error happens while fetching the unit.
     * @throws IllegalArgumentException if no unit exists with the provided id.
     */    
    public MeasurementUnit findById(long id)
    throws DAOException, IllegalArgumentException, ValidationException {
        return findById(id, null);
    }

    /**
     * Finds a measurement unit by its id, optionally filtering its translations by locale.
     *
     * @param id the id of the measurement unit to find.
     * @param locale the locale of the translation to include. If {@code null}, all translations are included.
     * @return the unit with the provided id and the requested translations.
     * @throws DAOException if an error happens while fetching the unit.
     * @throws IllegalArgumentException if no unit exists with the provided id.
     */
    public MeasurementUnit findById(long id, String locale)
    throws DAOException, ValidationException {
        final MeasurementUnit unit = measurementUnitDAO.get(id);

        final List<MeasurementUnitTranslation> translations = new ArrayList<>();
        if (locale == null) {
            translations.addAll(measurementUnitTranslationDAO.getByUnitId(id));
        } else {
            try {
                translations.add(measurementUnitTranslationDAO.getByIdAndLocale(id, locale));
            } catch (IllegalArgumentException e) {
                LOG.log(Level.WARNING, "No translation found for measurement unit with id " + id + " and locale " + locale, e);
                throw new ValidationException("No translation found for measurement unit with id " + id + " and locale " + locale);
            }
        }

        unit.setTranslations(translations);
        return unit;
    }

    /**
     * Finds measurement units by their type, optionally filtering their translations by locale.
     *
     * @param type the type of the measurement units to find.
     * @param locale the locale to filter the translations. If {@code null}, all translations are included.
     * @return the list of measurement units with the requested type and translations.
     * @throws DAOException if an error happens while fetching the units.
     * @throws IllegalArgumentException if an invalid unit type is provided.
     */
    public List<MeasurementUnit> findByType(UnitType type, String locale) 
    throws DAOException, IllegalArgumentException {
        final List<MeasurementUnit> units = measurementUnitDAO.getByType(type);
        if (units.isEmpty()) return units;

        attachTranslations(units, locale);
        return units;
    }

    /**
     * Finds the measurement units with the provided ids, including all their translations.
     *
     * @param ids the ids of the measurement units to find.
     * @return a map of the found units with their ids as keys, and all their translations. If no unit is found with a given id, that id will be ignored and no exception will be thrown.
     * @throws DAOException if an error happens while fetching the units.
     */
    public Map<Long, MeasurementUnit> findByIds(Collection<Long> ids, String locale)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedHashMap<>();

        final Set<Long> uniqueIds = new HashSet<>(ids); // Remove duplicates to avoid unnecessary database calls
        
        final List<MeasurementUnit> units = measurementUnitDAO.getByIds(uniqueIds);
        if (units.isEmpty()) return new LinkedHashMap<>();

        final Map<Long, MeasurementUnit> unitsById = new LinkedHashMap<>();
        for(Long id : ids) {
            for (MeasurementUnit unit: units) {
                if (unit.getId() == id) {
                    unit.setTranslations(new ArrayList<>());
                    unitsById.put(id, unit);
                }
            }
        }

        final List<MeasurementUnitTranslation> translations = measurementUnitTranslationDAO.getByUnitIds(uniqueIds, locale);
        for (MeasurementUnitTranslation translation : translations) {
            final MeasurementUnit unit = unitsById.get(translation.getId());
            if (unit != null) {
                unit.getTranslations().add(translation);
            }
        }

        return unitsById;
    }

    /**
     * Finds all the measurement units, including all their translations for all locales.
     *
     * @return the full list of measurement units with all their translations.
     * @throws DAOException if an error happens while fetching the units.
     */
    public List<MeasurementUnit> findAll() 
    throws DAOException {
        return findAll(null);
    }

    /**
     * Finds all the measurement units, optionally filtering their translations by locale.
     *
     * @param locale the locale to filter the translations. If {@code null}, all translations are included.
     * @return the list of measurement units with the requested translations.
     * @throws DAOException if an error happens while fetching the units.
     */
    public List<MeasurementUnit> findAll(String locale)
    throws DAOException {
        final List<MeasurementUnit> units = measurementUnitDAO.list();
        if (units.isEmpty()) return units;

        attachTranslations(units, locale);
        return units;
    }

    //============     WRITE     ============

    /**
     * Saves a new measurement unit in the database. The provided unit must have at least one translation,
     * and all translations must have valid locale and name fields. The id generated for the unit is
     * propagated to all its translations before they are persisted. The unit and all its translations
     * are persisted in a single transaction.
     *
     * @param unit the unit to save. Must not be {@code null}, must have valid abbreviation and type, and
     *             at least one translation with valid locale and name.
     * @return the persisted {@link MeasurementUnit}, with the generated id and the same translation list.
     * @throws DAOException if an error happens while saving the unit.
     * @throws IllegalArgumentException if the unit or any of its translations has invalid fields.
     */
    public MeasurementUnit save(MeasurementUnit unit)
    throws DAOException, IllegalArgumentException {
        requireNonNull(unit, "MeasurementUnit cannot be null");

        Connection conn = null;
        try {
            conn = measurementUnitDAO.getConnection(null);
            conn.setAutoCommit(false);

            final MeasurementUnit persistedUnit = measurementUnitDAO.create(unit, conn);

            if (unit.getTranslations() != null) {
                for (MeasurementUnitTranslation translation : unit.getTranslations()) {
                    translation.setId(persistedUnit.getId());
                    measurementUnitTranslationDAO.create(translation, conn);
                }
            }

            conn.commit();
            LOG.info("Measurement unit saved successfully");

            return persistedUnit;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    /**
     * Updates an existing measurement unit in the database. The provided unit must have a valid id that
     * exists in the database. Each translation in the provided unit will be created if it doesn't exist
     * for that locale, or updated if it does. The unit and its translations are persisted in a single
     * transaction.
     *
     * <p>Translations that exist in the database for this unit but are not present in {@code unit}
     * are <strong>not</strong> deleted by this method.</p>
     *
     * @param unit the unit to update. Must not be {@code null} and must have a valid id.
     * @return the updated {@link MeasurementUnit}.
     * @throws DAOException if an error happens while updating the unit.
     * @throws IllegalArgumentException if the unit or any of its translations has invalid fields,
     *                                  or if no unit exists with the provided id.
     */
    public MeasurementUnit update(MeasurementUnit unit)
    throws DAOException, IllegalArgumentException {
        requireNonNull(unit, "MeasurementUnit cannot be null");

        Connection conn = null;
        try {
            conn = measurementUnitDAO.getConnection(null);
            conn.setAutoCommit(false);

            measurementUnitDAO.update(unit, conn);

            // Index existing translations by locale so we know which ones to update vs. create.
            final Map<String, MeasurementUnitTranslation> existingByLocale = new HashMap<>();
            for (MeasurementUnitTranslation existing : measurementUnitTranslationDAO.getByUnitId(unit.getId())) {
                existingByLocale.put(existing.getLocale(), existing);
            }

            if (unit.getTranslations() != null) {
                for (MeasurementUnitTranslation translation : unit.getTranslations()) {
                    translation.setId(unit.getId());
                    if (existingByLocale.containsKey(translation.getLocale())) {
                        measurementUnitTranslationDAO.update(translation, conn);
                    } else {
                        measurementUnitTranslationDAO.create(translation, conn);
                    }
                }
            }


            conn.commit();
            LOG.info("Measurement unit updated successfully");

            return unit;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    //============     DELETE     ============

    /**
     * Deletes a measurement unit from the database. Its translations are deleted automatically
     * by the database via the ON DELETE CASCADE foreign key.
     *
     * @param unitId the id of the unit to delete.
     * @throws DAOException if an error happens while deleting the unit.
     * @throws IllegalArgumentException if no unit exists with the provided id.
     */    
    public void delete(long unitId)
    throws DAOException, IllegalArgumentException {
        measurementUnitDAO.delete(unitId);
    }

    //============     INTERNAL HELPERS     ============

    /**
     * Loads the translations for each unit in the list, filtered by locale if provided.
     */
    private void attachTranslations(List<MeasurementUnit> units, String locale)
    throws DAOException {
        for (MeasurementUnit unit : units) {
            final List<MeasurementUnitTranslation> translations = new ArrayList<>();
            if (locale == null) {
                translations.addAll(measurementUnitTranslationDAO.getByUnitId(unit.getId()));
            } else {
                try {
                    translations.add(measurementUnitTranslationDAO.getByIdAndLocale(unit.getId(), locale));
                } catch (IllegalArgumentException e) {
                    // No translation in that locale for this unit; skip.
                }
            }
            unit.setTranslations(translations);
        }
    }

}
