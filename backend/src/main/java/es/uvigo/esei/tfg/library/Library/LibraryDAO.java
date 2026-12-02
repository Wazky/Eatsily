package es.uvigo.esei.tfg.library.Library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.persistence.DAO;
import es.uvigo.esei.tfg.user.User.User;

/**
 * DAO class for the {@link Library} entities.
 */
public class LibraryDAO extends DAO {
    private final static Logger LOG = Logger.getLogger(LibraryDAO.class.getName());

    private final static String USER_PREFIX = "user_";

    private final static String SELECT_WITH_USER = "SELECT l.*," +
        " u.username AS " + USER_PREFIX + "username" +
        " FROM libraries l" +
        " JOIN users u ON l.user_id = u.id_user";

    //============     CREATE     ============

    public Library create(Library library)
    throws DAOException, IllegalArgumentException {
        return create(library, null);
    }

    /**
     * Persists a new library in the database. The library's ID will be
     * set to the generated value upon successful creation.
     *
     * @param library The library to create. Must not be null and must have a user, name, icon and color.
     * @param externalConnection an optional connection to use (for transactions).
     * @return The created library with its ID set.
     * @throws IllegalArgumentException if the library does not pass the integrity checks.
     * @throws DAOException if a database error occurs during creation.
     */
    public Library create(Library library, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureLibraryDataIntegrity(library);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "INSERT INTO libraries" +
                " (user_id, name, description, icon, color, is_public)" +
                " VALUES (?, ?, ?, ?, ?, ?)";

            try (final PreparedStatement statement = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
                statement.setLong(1, library.getUser().getId());
                statement.setString(2, library.getName());
                statement.setString(3, library.getDescription());
                statement.setString(4, library.getIcon());
                statement.setString(5, library.getColor());
                statement.setBoolean(6, library.isPublic());

                if (statement.executeUpdate() == 1) {
                    try (final ResultSet result = statement.getGeneratedKeys()) {
                        if (result.next()) {
                            library.setId(result.getLong(1));
                            library.setCreatedAt(LocalDateTime.now());
                            library.setUpdatedAt(library.getCreatedAt());
                            return library;
                        } else {
                            LOG.log(Level.SEVERE, "Failed to retrieve generated library ID");
                            throw new DAOException("Failed to retrieve generated library ID");
                        }
                    }
                } else {
                    LOG.log(Level.SEVERE, "Failed to create library, no rows affected");
                    throw new DAOException("Failed to create library, no rows affected");
                }
            }

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error creating library: " + ex.getMessage(), ex);
            throw new DAOException("Error creating library", ex);

        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     READ     ============

    /**
     * Retrieves a library by its ID, with the owner's username.
     *
     * @param id The ID of the library to retrieve.
     * @return The library with the given ID, or null if no such library exists.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public Library get(long id)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = SELECT_WITH_USER + " WHERE l.id_library = ?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);

                try (final ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return rowToEntity(result);
                    } else {
                        return null; // No library found with the given ID
                    }
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error retrieving library: " + ex.getMessage(), ex);
            throw new DAOException("Error retrieving library", ex);
        }
    }

    /**
     * Retrieves all libraries (public and private) of a user, ordered by creation date (newest first).
     *
     * @param userId The ID of the owner.
     * @return A list of the user's libraries. Empty if the user has none.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<Library> getByUserId(long userId)
    throws DAOException {
        return listByUser(userId, false);
    }

    /**
     * Retrieves the public libraries of a user, ordered by creation date (newest first).
     *
     * @param userId The ID of the owner.
     * @return A list of the user's public libraries. Empty if the user has none.
     * @throws DAOException if a database error occurs during retrieval.
     */
    public List<Library> getPublicByUserId(long userId)
    throws DAOException {
        return listByUser(userId, true);
    }

    private List<Library> listByUser(long userId, boolean publicOnly)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = SELECT_WITH_USER +
                " WHERE l.user_id = ?" +
                (publicOnly ? " AND l.is_public = TRUE" : "") +
                " ORDER BY l.created_at DESC";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, userId);

                try (final ResultSet result = statement.executeQuery()) {
                    List<Library> libraries = new LinkedList<>();
                    while (result.next()) {
                        libraries.add(rowToEntity(result));
                    }
                    return libraries;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error retrieving libraries by user ID: ", e);
            throw new DAOException(e);
        }
    }

    //============     UPDATE     ============

    public void update(Library library)
    throws DAOException, IllegalArgumentException {
        update(library, null);
    }

    /**
     * Updates the editable data of an existing library (name, description, icon, color and visibility).
     * The library is identified by its ID; its owner cannot be changed.
     *
     * @param library The library to update. Must not be null and must have a valid ID.
     * @param externalConnection an optional connection to use (for transactions).
     * @throws IllegalArgumentException if the library does not pass the integrity checks or no library with its ID exists.
     * @throws DAOException if a database error occurs during the update.
     */
    public void update(Library library, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        ensureLibraryDataIntegrity(library);

        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "UPDATE libraries SET" +
                " name=?, description=?, icon=?, color=?, is_public=?, updated_at=NOW()" +
                " WHERE id_library=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, library.getName());
                statement.setString(2, library.getDescription());
                statement.setString(3, library.getIcon());
                statement.setString(4, library.getColor());
                statement.setBoolean(5, library.isPublic());
                statement.setLong(6, library.getId());

                if (statement.executeUpdate() == 0) {
                    LOG.log(Level.SEVERE, "No library found with ID: " + library.getId());
                    throw new IllegalArgumentException("No library found with ID: " + library.getId());
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error updating library: " + ex.getMessage(), ex);
            throw new DAOException("Error updating library", ex);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     DELETE     ============

    public void delete(long id)
    throws DAOException, IllegalArgumentException {
        delete(id, null);
    }

    /**
     * Deletes a library by its ID. Its recipe memberships are removed by
     * {@code ON DELETE CASCADE}; the recipes themselves are not touched.
     *
     * @param id The ID of the library to delete.
     * @param externalConnection an optional connection to use (for transactions).
     * @throws IllegalArgumentException if no library with the given ID exists.
     * @throws DAOException if a database error occurs during deletion.
     */
    public void delete(long id, Connection externalConnection)
    throws DAOException, IllegalArgumentException {
        boolean isExternalConnection = isExternalConnection(externalConnection);
        Connection conn = null;

        try {
            conn = this.getConnection(externalConnection);

            final String query = "DELETE FROM libraries WHERE id_library=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, id);

                if (statement.executeUpdate() == 0) {
                    LOG.log(Level.SEVERE, "No library found with ID: " + id);
                    throw new IllegalArgumentException("No library found with ID: " + id);
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error deleting library: " + ex.getMessage(), ex);
            throw new DAOException("Error deleting library", ex);
        } finally {
            closeConnection(conn, isExternalConnection);
        }
    }

    //============     OTHER METHODS     ============

    /**
     * Checks if a given user is the owner of a specific library.
     *
     * @param libraryId The ID of the library to check.
     * @param userId The ID of the user to check ownership for.
     * @return true if the user is the owner of the library, false otherwise.
     * @throws DAOException if a database error occurs during the check.
     */
    public boolean isOwner(long libraryId, long userId)
    throws DAOException {
        try (final Connection conn = this.getConnection(null)) {
            final String query = "SELECT COUNT(*) FROM libraries WHERE id_library=? AND user_id=?";

            try (final PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setLong(1, libraryId);
                statement.setLong(2, userId);

                try (final ResultSet result = statement.executeQuery()) {
                    return result.next() && result.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Error checking library ownership: " + ex.getMessage(), ex);
            throw new DAOException("Error checking library ownership", ex);
        }
    }

    //============     AUXILIARY METHODS     ============

    /**
     * Converts a ResultSet row into a Library entity. This method assumes that the ResultSet is
     * already positioned at the correct row.
     *
     * @param result The ResultSet containing the library data.
     * @return A Library entity populated with the data from the ResultSet.
     * @throws SQLException if an error occurs while accessing the ResultSet.
     */
    private Library rowToEntity(ResultSet result) throws SQLException {
        Set<String> columnNames = this.getColumnNames(result);

        Library library = new Library();
        library.setId(result.getLong("id_library"));
        library.setName(result.getString("name"));
        library.setDescription(result.getString("description"));
        library.setIcon(result.getString("icon"));
        library.setColor(result.getString("color"));
        library.setPublic(result.getBoolean("is_public"));

        User user = new User(result.getLong("user_id"));
        if (columnNames.contains(USER_PREFIX + "username")) {
            user.setUsername(result.getString(USER_PREFIX + "username"));
        }
        library.setUser(user);

        Timestamp createdAt = result.getTimestamp("created_at");
        if (createdAt != null) {
            library.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = result.getTimestamp("updated_at");
        if (updatedAt != null) {
            library.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return library;
    }

    /**
     * Validates the structural integrity of a Library before it is created or updated: not null,
     * with an owner, a name, an icon and a color. Business rules (lengths, allowed icon and
     * color keys) are checked by the service.
     *
     * @param library The library to validate.
     * @throws IllegalArgumentException if any of the integrity checks fail.
     */
    private void ensureLibraryDataIntegrity(Library library)
    throws IllegalArgumentException {
        if (library == null) {
            throw new IllegalArgumentException("Library cannot be null");
        }
        if (library.getUser() == null) {
            throw new IllegalArgumentException("Library must have an associated user");
        }
        if (library.getName() == null || library.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Library name cannot be null or blank");
        }
        if (library.getIcon() == null || library.getColor() == null) {
            throw new IllegalArgumentException("Library icon and color cannot be null");
        }
    }

}