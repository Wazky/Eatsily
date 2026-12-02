package es.uvigo.esei.tfg.library;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.exceptions.NotFoundException;
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.common.rest.BaseResource;
import es.uvigo.esei.tfg.common.security.JwtUtil;
import es.uvigo.esei.tfg.common.security.Secured;
import es.uvigo.esei.tfg.library.Library.LibraryDetailResponse;
import es.uvigo.esei.tfg.library.Library.LibraryRequest;
import es.uvigo.esei.tfg.library.Library.LibraryResponse;

/**
 * REST resource for managing recipe libraries.
 */
@Secured
@Path("/libraries")
@Produces(MediaType.APPLICATION_JSON)
public class LibraryResource extends BaseResource {
    private final static Logger LOG = Logger.getLogger(LibraryResource.class.getName());

    private final LibraryService libraryService;
    private final JwtUtil jwtUtil;

    /**
     * Constructs a new instance of {@link LibraryResource}.
     */
    public LibraryResource() {
        this.libraryService = new LibraryService();
        this.jwtUtil = new JwtUtil();
    }

    LibraryResource(LibraryService libraryService, JwtUtil jwtUtil) {
        this.libraryService = libraryService;
        this.jwtUtil = jwtUtil;
    }

    //============     CREATE     ============

    /**
     * Creates a new library owned by the authenticated user.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param request The library data. Missing icon or color take the default ones.
     * @return A Response containing the created library or an error message.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response add(
        @HeaderParam("Authorization") String authHeader,
        LibraryRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            LibraryResponse response = this.libraryService.createLibrary(request, username);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed creating library: " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data creating library: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error creating library", e);
            return internalServerError("Internal server error while creating library");
        }
    }

    /**
     * Adds a recipe to a library of the authenticated user. The recipe must be public or
     * authored by the user. Adding it twice has no effect.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the library.
     * @param recipeId The ID of the recipe to add.
     * @return A Response containing the library with its updated recipe count, or an error message.
     */
    @PUT
    @Path("/{id}/recipes/{recipeId}")
    public Response addRecipe(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("recipeId") long recipeId
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            LibraryResponse response = this.libraryService.addRecipe(id, recipeId, username);
            return ok(response);

        } catch (NotFoundException nfe) {
            LOG.log(Level.FINE, nfe.getMessage(), nfe);
            return notFound(nfe.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied adding recipe " + recipeId + " to library " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error adding recipe " + recipeId + " to library " + id, e);
            return internalServerError("Internal server error while adding recipe to library");
        }
    }

    //============     READ     ============

    /**
     * Lists the public libraries of a user.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param owner The username of the owner of the libraries.
     * @return A Response containing the owner's public libraries or an error message.
     */
    @GET
    public Response listByOwner(
        @HeaderParam("Authorization") String authHeader,
        @QueryParam("owner") String owner
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            List<LibraryResponse> response = this.libraryService.getPublicLibraries(owner, username);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Invalid libraries listing: " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());

        } catch (NotFoundException nfe) {
            LOG.log(Level.FINE, nfe.getMessage(), nfe);
            return notFound(nfe.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid token or user not found: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error listing libraries of " + owner, e);
            return internalServerError("Internal server error while listing libraries");
        }
    }

    /**
     * Lists all the libraries (public and private) of the authenticated user.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param recipeId Optional recipe ID: if present, every library tells whether it contains that recipe.
     * @return A Response containing the user's libraries or an error message.
     */
    @GET
    @Path("/my")
    public Response listMyLibraries(
        @HeaderParam("Authorization") String authHeader,
        @QueryParam("recipeId") Long recipeId
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            List<LibraryResponse> response = this.libraryService.getUserLibraries(username, recipeId);
            return ok(response);

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid token or user not found: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error listing user's libraries", e);
            return internalServerError("Internal server error while listing user's libraries");
        }
    }

    /**
     * Retrieves a library with its recipes visible to the user, newest added first.
     * Another user's private library is reported as not found.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the library.
     * @param locale Optional locale for the recipe translations (with fallback, as in "my recipes").
     * @return A Response containing the library with its recipes or an error message.
     */
    @GET
    @Path("/{id}")
    public Response get(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @QueryParam("locale") String locale
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            LibraryDetailResponse response = this.libraryService.getLibrary(id, username, locale);
            return ok(response);

        } catch (NotFoundException nfe) {
            LOG.log(Level.FINE, nfe.getMessage(), nfe);
            return notFound(nfe.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid token or user not found: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error getting library " + id, e);
            return internalServerError("Internal server error while getting library");
        }
    }

    //============     UPDATE     ============

    /**
     * Updates a library of the authenticated user (every field is replaced).
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the library to update.
     * @param request The new library data.
     * @return A Response containing the updated library or an error message.
     */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response update(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        LibraryRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            LibraryResponse response = this.libraryService.updateLibrary(id, request, username);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed updating library " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());

        } catch (NotFoundException nfe) {
            LOG.log(Level.FINE, nfe.getMessage(), nfe);
            return notFound(nfe.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied updating library " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error updating library " + id, e);
            return internalServerError("Internal server error while updating library");
        }
    }

    //============     DELETE     ============

    /**
     * Deletes a library of the authenticated user. Its recipes are not deleted.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the library to delete.
     * @return A Response containing the deleted ID or an error message.
     */
    @DELETE
    @Path("/{id}")
    public Response delete(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            this.libraryService.deleteLibrary(id, username);
            return ok(id);

        } catch (NotFoundException nfe) {
            LOG.log(Level.FINE, nfe.getMessage(), nfe);
            return notFound(nfe.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Access denied deleting library " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error deleting library " + id, e);
            return internalServerError("Internal server error while deleting library");
        }
    }

    /**
     * Removes a recipe from a library of the authenticated user. Removing a recipe that is
     * not in the library has no effect. The recipe itself is not deleted.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the library.
     * @param recipeId The ID of the recipe to remove.
     * @return A Response containing the library with its updated recipe count, or an error message.
     */
    @DELETE
    @Path("/{id}/recipes/{recipeId}")
    public Response removeRecipe(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("recipeId") long recipeId
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            LibraryResponse response = this.libraryService.removeRecipe(id, recipeId, username);
            return ok(response);

        } catch (NotFoundException nfe) {
            LOG.log(Level.FINE, nfe.getMessage(), nfe);
            return notFound(nfe.getMessage());

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Access denied removing recipe " + recipeId + " from library " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error removing recipe " + recipeId + " from library " + id, e);
            return internalServerError("Internal server error while removing recipe from library");
        }
    }

}