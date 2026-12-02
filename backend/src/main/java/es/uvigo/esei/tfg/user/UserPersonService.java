package es.uvigo.esei.tfg.user;

import es.uvigo.esei.tfg.user.Person.PeopleDAO;
import es.uvigo.esei.tfg.user.User.UsersDAO;
import es.uvigo.esei.tfg.user.UserProfileResponse;
import es.uvigo.esei.tfg.user.RegisterRequest;
import es.uvigo.esei.tfg.user.Person.Person;
import es.uvigo.esei.tfg.user.Token.TokenResponse;
import es.uvigo.esei.tfg.user.User.User;

import es.uvigo.esei.tfg.common.config.AppConfig;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.common.rest.ErrorResponse;
import es.uvigo.esei.tfg.common.security.JwtUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;


import org.mindrot.jbcrypt.BCrypt;

public class UserPersonService {
    private final static Logger LOG = Logger.getLogger(UserPersonService.class.getName());

    private final static String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    private final static String PASSWORD_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$";
    private final static int NAME_MAX_LENGTH = 50;
    private final static int SURNAME_MAX_LENGTH = 100;
    private final static int EMAIL_MAX_LENGTH = 100;

    private final UsersDAO usersDAO;
    private final PeopleDAO peopleDAO;
    private final JwtUtil jwtUtil;
    private final TokenManagementService tokenManagementService;

    public UserPersonService() {
        this.usersDAO = new UsersDAO();
        this.peopleDAO = new PeopleDAO();
        this.jwtUtil = new JwtUtil();
        this.tokenManagementService = new TokenManagementService();
    }

    /**
     * Creates a new user and the associated person record in the database within a transaction.
     * This method ensures that both the user and person records are created successfully, 
     * and if any error occurs, the transaction is rolled back to maintain data integrity.
     * 
     * @param credentials the registration credentials containing the user information to be stored in the database.
     * @return a {@link User} entity representing the newly created user.
     * @throws DAOException if an error occurs while accessing the data source or if the transaction fails.
     */
    public User createUser(RegisterRequest credentials) 
    throws DAOException {
        Connection conn = null;
        
        try {            
            conn = usersDAO.getConnection(null);
            conn.setAutoCommit(false); 

            // Create person
            final Person person = peopleDAO.create(new Person(credentials.getName(), credentials.getSurname()), conn);

            // Create user and associate with person
            User user = credentialsToUser(credentials);
            user.setPerson(person);
            user = usersDAO.create(user, conn);
        
            // Commit the transaction if everything is successful
            conn.commit(); 
            LOG.info("User registered successfully: " + user.getUsername());

            return user;

        // Rollback the transaction in case of any error
        } catch (SQLException | DAOException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    LOG.warning("Transaction rolled back due to error: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    LOG.log(Level.SEVERE, "Error rolling back transaction", rollbackEx);
                    throw new DAOException("Error rolling back transaction: " + rollbackEx.getMessage(), rollbackEx);
                }
            }
            
            LOG.log(Level.SEVERE, "Error creating user", e);
            throw new DAOException(e);

        // Finally block to ensure the connection is closed
        } finally {
            if (conn != null) {
                try {                    
                    conn.close();
                } catch (SQLException closeEx) {
                    LOG.log(Level.SEVERE, "Error closing connection", closeEx);
                }
            }
        }
    }

    public UserProfileResponse getById(long id)
    throws IllegalArgumentException, DAOException {
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be a positive number");
        }

        User user = usersDAO.get(id);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        return toProfileResponse(user);
    }

    public UserProfileResponse getProfile(String authHeader) 
    throws IllegalArgumentException, DAOException {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid Authorization header");
        }

        String token = jwtUtil.extractTokenFromHeader(authHeader);
        if (token == null) {
            throw new IllegalArgumentException("Invalid or missing token in Authorization header");
        }

        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null) {
            throw new IllegalArgumentException("Invalid token: unable to extract username");
        }

        User user = usersDAO.getByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found for username: " + username);
        }

        return toProfileResponse(user);
    }

    /**
     * Replaces the name and surname of the given user.
     *
     * @param username the username of the authenticated user.
     * @param request the new name and surname. Both are required and trimmed.
     * @return the updated profile.
     * @throws ValidationException if a field is missing or too long.
     * @throws DAOException if an error occurs while accessing the data source.
     */
    public UserProfileResponse updatePersonalData(String username, UpdatePersonalDataRequest request)
    throws ValidationException, DAOException {
        if (request == null) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Request body is required", "name");
        }

        String name = requiredText(request.getName(), "name", NAME_MAX_LENGTH);
        String surname = requiredText(request.getSurname(), "surname", SURNAME_MAX_LENGTH);

        User user = usersDAO.getByUsername(username);

        Person person = new Person(user.getPerson().getId());
        person.setName(name);
        person.setSurname(surname);
        peopleDAO.update(person);

        return toProfileResponse(user);
    }

    /**
     * Replaces the email of the given user after checking their current password.
     * Setting the same email the user already has is accepted and changes nothing.
     *
     * @param username the username of the authenticated user.
     * @param request the new email and the current password.
     * @return the updated profile.
     * @throws ValidationException if the email is missing, too long, malformed or already
     *         used by another user, or if the current password is wrong.
     * @throws DAOException if an error occurs while accessing the data source.
     */
    public UserProfileResponse updateEmail(String username, UpdateEmailRequest request)
    throws ValidationException, DAOException {
        if (request == null) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Request body is required", "email");
        }

        String email = requiredText(request.getEmail(), "email", EMAIL_MAX_LENGTH);
        if (!email.matches(EMAIL_PATTERN)) {
            throw validationError("VALIDATION.INVALID_EMAIL_FORMAT", "Invalid email format", "email");
        }

        User user = usersDAO.getByUsername(username);
        checkCurrentPassword(user, request.getCurrentPassword());

        if (!email.equals(user.getEmail())) {
            if (usersDAO.existsByEmail(email)) {
                throw validationError("ACCOUNT.EMAIL_ALREADY_EXISTS", "Email already exists", "email");
            }
            usersDAO.updateEmail(user.getId(), email);
            user.setEmail(email);
        }

        return toProfileResponse(user);
    }

    /**
     * Replaces the password of the given user after checking their current one.
     * In the same transaction, every refresh token of the user is revoked and a new
     * pair is issued for the session that made the change, so the other sessions end
     * when their access token expires.
     *
     * @param username the username of the authenticated user.
     * @param request the current and the new password.
     * @return the new access and refresh tokens for this session.
     * @throws ValidationException if the current password is wrong, or the new one is
     *         missing, too weak or equal to the current one.
     * @throws DAOException if an error occurs while accessing the data source.
     */
    public TokenResponse changePassword(String username, ChangePasswordRequest request)
    throws ValidationException, DAOException {
        if (request == null) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Request body is required", "currentPassword");
        }

        User user = usersDAO.getByUsername(username);
        checkCurrentPassword(user, request.getCurrentPassword());

        String newPassword = request.getNewPassword();
        if (newPassword == null || newPassword.isEmpty()) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Field is required", "newPassword");
        }
        if (!newPassword.matches(PASSWORD_PATTERN)) {
            throw validationError(
                "VALIDATION.INVALID_PASSWORD_FORMAT",
                "Password must be at least 8 characters long and include both letters and numbers",
                "newPassword"
            );
        }
        if (newPassword.equals(request.getCurrentPassword())) {
            throw validationError("ACCOUNT.SAME_PASSWORD", "New password must be different", "newPassword");
        }

        String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        Connection conn = null;

        try {
            conn = usersDAO.getConnection(null);
            conn.setAutoCommit(false);

            usersDAO.updatePasswordHash(user.getId(), newHash, conn);
            TokenResponse tokens = tokenManagementService.refreshTokens(user, conn);

            conn.commit();
            LOG.info("Password changed for user: " + username);

            return tokens;

        } catch (SQLException | DAOException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    LOG.log(Level.SEVERE, "Error rolling back transaction", rollbackEx);
                }
            }

            LOG.log(Level.SEVERE, "Error changing password", e);
            throw new DAOException(e);

        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    LOG.log(Level.SEVERE, "Error closing connection", closeEx);
                }
            }
        }
    }

    /**
     * Replaces the preferred locale of the given user. A null or blank locale
     * removes the preference.
     *
     * @param username the username of the authenticated user.
     * @param request the new locale, one of the supported ones, or null/blank.
     * @return the updated profile.
     * @throws ValidationException if the locale is not supported.
     * @throws DAOException if an error occurs while accessing the data source.
     */
    public UserProfileResponse updatePreferences(String username, UpdatePreferencesRequest request)
    throws ValidationException, DAOException {
        if (request == null) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Request body is required", "locale");
        }

        String locale = (request.getLocale() == null) ? "" : request.getLocale().trim();
        if (locale.isEmpty()) {
            locale = null;
        } else if (!AppConfig.getInstance().getLocaleConfig().isSupported(locale)) {
            throw validationError("VALIDATION.UNSUPPORTED_LOCALE", "Unsupported locale", "locale");
        }

        User user = usersDAO.getByUsername(username);
        usersDAO.updatePreferredLocale(user.getId(), locale);
        user.setPreferredLocale(locale);

        return toProfileResponse(user);
    }

    /**
     * Deletes the account of the given user after checking their current password.
     * In one transaction, the user and its person are deleted; the database deletes
     * its tokens, recipes and libraries (ON DELETE CASCADE), so its recipes also
     * disappear from other users' libraries.
     *
     * @param username the username of the authenticated user.
     * @param request the current password.
     * @throws ValidationException if the current password is missing or wrong.
     * @throws DAOException if an error occurs while accessing the data source.
     */
    public void deleteAccount(String username, DeleteAccountRequest request)
    throws ValidationException, DAOException {
        if (request == null) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Request body is required", "currentPassword");
        }

        User user = usersDAO.getByUsername(username);
        checkCurrentPassword(user, request.getCurrentPassword());

        Connection conn = null;

        try {
            conn = usersDAO.getConnection(null);
            conn.setAutoCommit(false);

            usersDAO.delete(user.getId(), conn);
            peopleDAO.delete(user.getPerson().getId(), conn);

            conn.commit();
            LOG.info("Account deleted for user: " + username);

        } catch (SQLException | DAOException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    LOG.log(Level.SEVERE, "Error rolling back transaction", rollbackEx);
                }
            }

            LOG.log(Level.SEVERE, "Error deleting account", e);
            throw new DAOException(e);

        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    LOG.log(Level.SEVERE, "Error closing connection", closeEx);
                }
            }
        }
    }

    /**
     * Builds the profile response of a user, loading its associated person.
     *
     * @param user the user, with at least its person id.
     * @return the profile of the user.
     * @throws DAOException if an error occurs while loading the person.
     */
    private UserProfileResponse toProfileResponse(User user)
    throws DAOException {
        Person person = peopleDAO.get(user.getPerson().getId());

        LocalDate lastLoginDate = null;
        if (user.getLastLogin() != null) {
            lastLoginDate = user.getLastLogin().toLocalDate();
        }

        return new UserProfileResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole(),
            user.getCreationDate().toLocalDate(),
            lastLoginDate,
            user.getPreferredLocale(),
            person.getName(),
            person.getSurname()
        );
    }

    /**
     * Checks the password the user typed to confirm a sensitive change.
     * A wrong password is reported as a validation error (400), not as 401, so the
     * client does not take it as an expired session. It does not count as a failed login.
     *
     * @param user the user whose password is checked.
     * @param password the password typed by the user.
     * @throws ValidationException if the password is missing or wrong.
     */
    private void checkCurrentPassword(User user, String password)
    throws ValidationException {
        if (password == null || password.isEmpty() || !BCrypt.checkpw(password, user.getPasswordHash())) {
            throw validationError("ACCOUNT.WRONG_PASSWORD", "Current password is incorrect", "currentPassword");
        }
    }

    /**
     * Trims a required text field and checks its length.
     *
     * @param value the value to check.
     * @param field the name of the field, sent back in the error details.
     * @param maxLength the maximum length allowed after trimming.
     * @return the trimmed value.
     * @throws ValidationException if the value is blank or too long.
     */
    private String requiredText(String value, String field, int maxLength)
    throws ValidationException {
        String trimmed = (value == null) ? "" : value.trim();

        if (trimmed.isEmpty()) {
            throw validationError("VALIDATION.REQUIRED_FIELD", "Field is required", field);
        }

        if (trimmed.length() > maxLength) {
            ValidationException error = validationError("VALIDATION.FIELD_TOO_LONG", "Field is too long", field);
            error.getError().getDetails().put("maxLength", maxLength);
            throw error;
        }

        return trimmed;
    }

    private ValidationException validationError(String code, String message, String field) {
        Map<String, Object> details = new HashMap<>();
        details.put("field", field);
        return new ValidationException(new ErrorResponse(code, message, details));
    }

    /**
     * Converts the provided registration credentials into a {@link User} entity.
     * 
     * @param credentials the registration credentials to convert.
     * @return a {@link User} entity with the data from the registration credentials.
     */
    private User credentialsToUser(RegisterRequest credentials) {
        User user = new User();

        user.setUsername(credentials.getUsername());
        user.setEmail(credentials.getEmail());

        // Hash the password before storing
        String passwordHash = BCrypt.hashpw(credentials.getPassword(), BCrypt.gensalt());
        user.setPasswordHash(passwordHash);

        return user;
    }

}
