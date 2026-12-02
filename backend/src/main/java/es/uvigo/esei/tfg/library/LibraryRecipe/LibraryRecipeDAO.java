package es.uvigo.esei.tfg.library.LibraryRecipe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.persistence.DAO;

/**
 * DAO class for the {@link LibraryRecipe} entities (table {@code library_recipes}).
 *
 * <p>The read methods apply the library visibility rule: a recipe of a library is shown to a
 * viewer only if it is public or the viewer is its author. It is checked here, in SQL, so the
 * listed recipes and the recipe counts always agree.</p>
 */
public class LibraryRecipeDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(LibraryRecipeDAO.class.getName());

    private final static String VISIBLE_TO_VIEWER = "(r.is_public = TRUE OR r.user_id = ?)";

    //============     CREATE     ============

    /**
     * Adds a recipe to a library. Adding a recipe that is already in the library does nothing
     * (its original {@code added_at} is kept). Unlike {@code INSERT IGNORE}, a nonexistent
     * library or recipe still fails with a foreign key error.
     *
     * @param libraryRecipe the membership to add.
     * @return the membership, with {@code addedAt} set if it was null.
     * @throws IllegalArgumentException if libraryRecipe is null.
     * @throws DAOException if a database error occurs (including a nonexistent library or recipe).
     */
    public LibraryRecipe add(LibraryRecipe libraryRecipe)
    throws DAOException, IllegalArgumentException {
        if (libraryRecipe == null) {
            throw new IllegalArgumentException("Library recipe cannot be null");
        }

        try (final Connection conn = this.getConnection(null)) {
            final String query = "INSERT INTO library_recipes (library_id, recipe_id) VALUES (?, ?)" +
                " ON DUPLICATE KEY UPDATE added_at = added_at";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, libraryRecipe.getLibraryId());
                statement.setLong(2, libraryRecipe.getRecipeId());
                statement.executeUpdate();

                if (libraryRecipe.getAddedAt() == null) {
                    libraryRecipe.setAddedAt(LocalDateTime.now());
                }
                return libraryRecipe;
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error adding recipe to library: " + ex.getMessage(), ex);
            throw new DAOException("Error adding recipe to library", ex);
        }
    }

    //============     READ     ============

    /**
     * Retrieves the recipes of a library that are visible to the viewer, newest added first.
     *
     * @param libraryId the ID of the library.
     * @param viewerId the ID of the user viewing the library.
     * @return the visible memberships of the library. Empty if there are none.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<LibraryRecipe> getVisibleByLibraryId(long libraryId, long viewerId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT lr.* FROM library_recipes lr" +
                " JOIN recipes r ON lr.recipe_id = r.id_recipe" +
                " WHERE lr.library_id = ? AND " + VISIBLE_TO_VIEWER +
                " ORDER BY lr.added_at DESC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, libraryId);
                statement.setLong(2, viewerId);

                try (final ResultSet result = statement.executeQuery()) {
                    List<LibraryRecipe> libraryRecipes = new LinkedList<>();
                    while (result.next()) {
                        libraryRecipes.add(rowToEntity(result));
                    }
                    return libraryRecipes;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error retrieving recipes of library " + libraryId + ": ", e);
            throw new DAOException(e);
        }
    }

    /**
     * Counts, in a single query, the recipes visible to the viewer in each of the given libraries.
     *
     * @param libraryIds the IDs of the libraries.
     * @param viewerId the ID of the user viewing the libraries.
     * @return a map library ID → number of visible recipes. Libraries with no visible recipes are not included.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public Map<Long, Integer> countVisibleByLibraryIds(Collection<Long> libraryIds, long viewerId)
    throws DAOException {
        final Map<Long, Integer> counts = new HashMap<>();
        if (libraryIds == null || libraryIds.isEmpty()) {
            return counts;
        }

        final String placeholders = libraryIds.stream().map(id -> "?").collect(Collectors.joining(", "));
        final String query = "SELECT lr.library_id, COUNT(*) AS recipe_count" +
            " FROM library_recipes lr" +
            " JOIN recipes r ON lr.recipe_id = r.id_recipe" +
            " WHERE lr.library_id IN (" + placeholders + ") AND " + VISIBLE_TO_VIEWER +
            " GROUP BY lr.library_id";

        try (final Connection conn = this.getConnection(null)) {
            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                int index = 1;
                for (Long libraryId : libraryIds) {
                    statement.setLong(index++, libraryId);
                }
                statement.setLong(index, viewerId);

                try (final ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        counts.put(result.getLong("library_id"), result.getInt("recipe_count"));
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error counting recipes of libraries", e);
            throw new DAOException(e);
        }
        return counts;
    }

    /**
     * Retrieves which libraries of a user contain a given recipe (used to tick them in the
     * "save to library" dialog).
     *
     * @param recipeId the ID of the recipe.
     * @param userId the ID of the owner of the libraries.
     * @return the IDs of the user's libraries that contain the recipe. Empty if none.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public Set<Long> getLibraryIdsContaining(long recipeId, long userId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT lr.library_id FROM library_recipes lr" +
                " JOIN libraries l ON lr.library_id = l.id_library" +
                " WHERE lr.recipe_id = ? AND l.user_id = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, recipeId);
                statement.setLong(2, userId);

                try (final ResultSet result = statement.executeQuery()) {
                    Set<Long> libraryIds = new HashSet<>();
                    while (result.next()) {
                        libraryIds.add(result.getLong("library_id"));
                    }
                    return libraryIds;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error retrieving libraries containing recipe " + recipeId + ": ", e);
            throw new DAOException(e);
        }
    }

    //============     DELETE     ============

    /**
     * Removes a recipe from a library. Removing a recipe that is not in the library does nothing.
     *
     * @param libraryId the ID of the library.
     * @param recipeId the ID of the recipe.
     * @return true if the recipe was in the library and has been removed, false otherwise.
     * @throws DAOException if a database error occurs during deletion.
     */
    public boolean remove(long libraryId, long recipeId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "DELETE FROM library_recipes WHERE library_id = ? AND recipe_id = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, libraryId);
                statement.setLong(2, recipeId);
                return statement.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error removing recipe from library: " + ex.getMessage(), ex);
            throw new DAOException("Error removing recipe from library", ex);
        }
    }

    //============     AUXILIARY METHODS     ============

    private LibraryRecipe rowToEntity(ResultSet result) throws SQLException {
        LibraryRecipe libraryRecipe = new LibraryRecipe(result.getLong("library_id"), result.getLong("recipe_id"));

        Timestamp addedAt = result.getTimestamp("added_at");
        if (addedAt != null) {
            libraryRecipe.setAddedAt(addedAt.toLocalDateTime());
        }
        return libraryRecipe;
    }

}