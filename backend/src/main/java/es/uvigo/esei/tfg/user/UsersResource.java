package es.uvigo.esei.tfg.user;

import es.uvigo.esei.tfg.common.rest.BaseResource;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import es.uvigo.esei.tfg.user.UserProfileResponse;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.common.security.JwtUtil;
import es.uvigo.esei.tfg.common.security.Secured;
import es.uvigo.esei.tfg.user.UserPersonService;

/**
 * REST resource for managing users.
 * 
 * @author DRM
 */
@Secured
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
public class UsersResource extends BaseResource{
	private final static Logger LOG = Logger.getLogger(UsersResource.class.getName());
	
	private final UserPersonService userPersonService;
	private final JwtUtil jwtUtil;

	public UsersResource() {
		this(new UserPersonService(), new JwtUtil());
	}

	public UsersResource(UserPersonService userPersonService, JwtUtil jwtUtil) {
		this.userPersonService = userPersonService;
		this.jwtUtil = jwtUtil;
	}
	
	@GET
	@Path("/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserById(
		@PathParam("id") long id
	) {
		try {
			UserProfileResponse userProfileResponse = this.userPersonService.getById(id);
			return ok(userProfileResponse);

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid user ID provided", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error during user retrieval: ", e);
            return internalServerError("Internal server error during user retrieval");			
		}
	}

	@GET
	@Path("/profile")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUserProfile(
		@HeaderParam("Authorization") String authHeader
	) {
		try {
			UserProfileResponse userProfileResponse = this.userPersonService.getProfile(authHeader);
			return ok(userProfileResponse);

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid Authorization header provided", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
			LOG.log(Level.SEVERE, "Error during user profile retrieval: ", e);
			return internalServerError("Internal server error during user profile retrieval");
		}
	}

	/**
	 * Replaces the name and surname of the authenticated user.
	 *
	 * @param authHeader the Authorization header containing the JWT token.
	 * @param request the new name and surname.
	 * @return the updated profile, or a 400 with an error code if the data is invalid.
	 */
	@PUT
	@Path("/me/personal")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updatePersonalData(
		@HeaderParam("Authorization") String authHeader,
		UpdatePersonalDataRequest request
	) {
		try {
			String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
			return ok(this.userPersonService.updatePersonalData(username, request));

		} catch (ValidationException ve) {
			LOG.log(Level.FINE, "Invalid personal data: " + ve.getMessage(), ve);
			return badRequest(ve.getError());

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid request updating personal data", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
			LOG.log(Level.SEVERE, "Error updating personal data", e);
			return internalServerError("Internal server error while updating personal data");
		}
	}

	/**
	 * Replaces the email of the authenticated user. Requires the current password.
	 *
	 * @param authHeader the Authorization header containing the JWT token.
	 * @param request the new email and the current password.
	 * @return the updated profile, or a 400 with an error code if the email is invalid or
	 *         already used, or if the password is wrong.
	 */
	@PUT
	@Path("/me/email")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updateEmail(
		@HeaderParam("Authorization") String authHeader,
		UpdateEmailRequest request
	) {
		try {
			String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
			return ok(this.userPersonService.updateEmail(username, request));

		} catch (ValidationException ve) {
			LOG.log(Level.FINE, "Invalid email change: " + ve.getMessage(), ve);
			return badRequest(ve.getError());

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid request updating email", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
			LOG.log(Level.SEVERE, "Error updating email", e);
			return internalServerError("Internal server error while updating email");
		}
	}

	/**
	 * Replaces the password of the authenticated user. Requires the current password.
	 * Every refresh token of the user is revoked and a new pair is returned for this session.
	 *
	 * @param authHeader the Authorization header containing the JWT token.
	 * @param request the current and the new password.
	 * @return the new tokens, or a 400 with an error code if a password is wrong or invalid.
	 */
	@PUT
	@Path("/me/password")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response changePassword(
		@HeaderParam("Authorization") String authHeader,
		ChangePasswordRequest request
	) {
		try {
			String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
			return ok(this.userPersonService.changePassword(username, request));

		} catch (ValidationException ve) {
			LOG.log(Level.FINE, "Invalid password change: " + ve.getMessage(), ve);
			return badRequest(ve.getError());

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid request changing password", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
			LOG.log(Level.SEVERE, "Error changing password", e);
			return internalServerError("Internal server error while changing password");
		}
	}

	/**
	 * Replaces the preferred locale of the authenticated user. A null or blank locale
	 * removes the preference.
	 *
	 * @param authHeader the Authorization header containing the JWT token.
	 * @param request the new locale.
	 * @return the updated profile, or a 400 with an error code if the locale is not supported.
	 */
	@PUT
	@Path("/me/preferences")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updatePreferences(
		@HeaderParam("Authorization") String authHeader,
		UpdatePreferencesRequest request
	) {
		try {
			String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
			return ok(this.userPersonService.updatePreferences(username, request));

		} catch (ValidationException ve) {
			LOG.log(Level.FINE, "Invalid preferences: " + ve.getMessage(), ve);
			return badRequest(ve.getError());

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid request updating preferences", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
			LOG.log(Level.SEVERE, "Error updating preferences", e);
			return internalServerError("Internal server error while updating preferences");
		}
	}

	/**
	 * Deletes the account of the authenticated user, with its person, tokens, recipes
	 * and libraries. Requires the current password.
	 *
	 * @param authHeader the Authorization header containing the JWT token.
	 * @param request the current password.
	 * @return an empty 200, or a 400 with an error code if the password is wrong.
	 */
	@DELETE
	@Path("/me")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response deleteAccount(
		@HeaderParam("Authorization") String authHeader,
		DeleteAccountRequest request
	) {
		try {
			String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
			this.userPersonService.deleteAccount(username, request);
			return ok();

		} catch (ValidationException ve) {
			LOG.log(Level.FINE, "Invalid account deletion: " + ve.getMessage(), ve);
			return badRequest(ve.getError());

		} catch (IllegalArgumentException iae) {
			LOG.log(Level.FINE, "Invalid request deleting account", iae);
			return badRequest(iae.getMessage());

		} catch (DAOException e) {
			LOG.log(Level.SEVERE, "Error deleting account", e);
			return internalServerError("Internal server error while deleting account");
		}
	}

}
