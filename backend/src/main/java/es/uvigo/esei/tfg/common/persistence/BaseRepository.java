package es.uvigo.esei.tfg.common.persistence;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseRepository {
    private static final Logger LOG = Logger.getLogger(BaseRepository.class.getName());
    
    /**
     * Rolls back the provided connection. If the connection is {@code null} this is a no-op.
     * Any error thrown by the rollback itself is logged using the original failure cause as
     * context and never re-thrown, so the caller can propagate the original exception.
     *
     * @param conn the connection to roll back. May be {@code null}.
     * @param cause the exception that triggered the rollback, used only for logging context.
     */
    protected void rollback(Connection conn, Exception e) {
        if (conn != null) {
            try {
                conn.rollback();
                LOG.warning("Transaction rolled back due to error: " + e.getMessage());
            } catch (SQLException ex) {
                LOG.log(Level.SEVERE, "Error rolling back transaction", ex);
            }
        }
    }

    /**
     * Restores auto-commit and closes the provided connection. Designed to be called from a
     * {@code finally} block after a transactional operation: subclasses are expected to own
     * the connection (i.e. obtained it themselves via {@code getConnection(null)}). If the
     * connection is {@code null}, this is a no-op. Any failure while restoring auto-commit
     * or closing is logged but never re-thrown.
     *
     * @param conn the connection to close. May be {@code null}.
     */
    protected void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Error closing connection", e);
            }
        }
    }

}
