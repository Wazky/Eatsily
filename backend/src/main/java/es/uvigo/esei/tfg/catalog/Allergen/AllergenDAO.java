package es.uvigo.esei.tfg.catalog.Allergen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.common.exceptions.DAOException;

/**
 * DAO class for the {@link Allergen} entities. Allergens are seeded directly via SQL
 * (the 14 EU-recognized allergens), so this DAO is read-only.
 */
public class AllergenDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(AllergenDAO.class.getName());

    //============     READ     ============

    /**
     * Returns an allergen stored in the system.
     *
     * @param id the identifier of the allergen to retrieve.
     * @return an {@link Allergen} entity representing the retrieved allergen.
     * @throws DAOException if an error happens while retrieving the allergen.
     * @throws IllegalArgumentException if the provided identifier does not correspond to any existing allergen.
     */
    public Allergen get(long id)
    throws DAOException, IllegalArgumentException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM allergens WHERE id_allergen = ?";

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
            LOG.log(Level.SEVERE, "Error getting an allergen", e);
            throw new DAOException(e);
        }
    }

    /**
     * Batch-retrieves allergens by a set of ids. Designed to support repository batch
     * hydration and avoid N+1 queries when loading many allergens at once.
     *
     * @param ids the ids of the allergens to fetch. If {@code null} or empty, returns an empty list.
     * @return the allergens whose id matches any of the provided ids.
     * @throws DAOException if an error happens while retrieving the allergens.
     */
    public List<Allergen> getByIds(Collection<Long> ids)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedList<>();

        final StringJoiner placeholders = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < ids.size(); i++) {
            placeholders.add("?");
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM allergens" +
                " WHERE id_allergen IN " + placeholders.toString();

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                int index = 1;
                for (Long id : ids) {
                    statement.setLong(index++, id);
                }

                try (final ResultSet result = statement.executeQuery()) {
                    final List<Allergen> allergens = new LinkedList<>();
                    while (result.next()) {
                        allergens.add(rowToEntity(result));
                    }
                    return allergens;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting allergens by ids", e);
            throw new DAOException(e);
        }
    }

    /**
     * Returns a list of all allergens stored in the system.
     *
     * @return a list of {@link Allergen} entities representing all the allergens stored in the system.
     * @throws DAOException if an error happens while retrieving the allergens.
     */
    public List<Allergen> list()
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT * FROM allergens ORDER BY id_allergen ASC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                try (final ResultSet result = statement.executeQuery()) {
                    final List<Allergen> allergens = new LinkedList<>();
                    while (result.next()) {
                        allergens.add(rowToEntity(result));
                    }
                    return allergens;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error listing allergens", e);
            throw new DAOException(e);
        }
    }

    /**
     * Batch-retrieves the allergen ids linked to each of the provided ingredients through the
     * {@code ingredient_allergens} junction table. Designed for {@code AllergenRepository} to
     * resolve which allergens belong to a set of ingredients without an N+1 query per ingredient.
     *
     * @param ingredientIds the ids of the ingredients to look up. If {@code null} or empty, returns an empty map.
     * @return a map keyed by ingredient id, with the set of allergen ids linked to that ingredient as value.
     *         Ingredients with no linked allergens are absent from the map.
     * @throws DAOException if an error happens while retrieving the links.
     */
    public Map<Long, Set<Long>> getAllergenIdsByIngredientIds(Collection<Long> ingredientIds)
    throws DAOException {
        if (ingredientIds == null || ingredientIds.isEmpty()) return new HashMap<>();

        final StringJoiner placeholders = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < ingredientIds.size(); i++) {
            placeholders.add("?");
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT ingredient_id, allergen_id FROM ingredient_allergens" +
                " WHERE ingredient_id IN " + placeholders.toString();

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                int index = 1;
                for (Long id : ingredientIds) {
                    statement.setLong(index++, id);
                }

                try (final ResultSet result = statement.executeQuery()) {
                    final Map<Long, Set<Long>> allergenIdsByIngredientId = new HashMap<>();
                    while (result.next()) {
                        final long ingredientId = result.getLong("ingredient_id");
                        final long allergenId = result.getLong("allergen_id");
                        allergenIdsByIngredientId
                            .computeIfAbsent(ingredientId, key -> new HashSet<>())
                            .add(allergenId);
                    }
                    return allergenIdsByIngredientId;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error getting allergen ids by ingredient ids", e);
            throw new DAOException(e);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a ResultSet row into an Allergen entity.
     *
     * @param result the ResultSet containing the data of the allergen.
     * @return an Allergen entity representing the data in the ResultSet row.
     * @throws SQLException if an error happens while accessing the ResultSet data.
     */
    private Allergen rowToEntity(ResultSet result)
    throws SQLException {
        return new Allergen(
            result.getLong("id_allergen"),
            result.getString("code")
        );
    }

}