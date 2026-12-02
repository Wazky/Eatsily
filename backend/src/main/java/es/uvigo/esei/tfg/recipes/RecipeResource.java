package es.uvigo.esei.tfg.recipes;

import es.uvigo.esei.tfg.common.rest.BaseResource;
import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStep;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.annotation.Generated;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.FormParam;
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
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.common.security.Secured;
import es.uvigo.esei.tfg.recipes.RecipeManagementService;
import es.uvigo.esei.tfg.common.security.JwtUtil;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeDAO;
import es.uvigo.esei.tfg.recipes.RecipeStep.AddRecipeStepRequest;
import es.uvigo.esei.tfg.recipes.Recipe.AddRecipeTranslationRequest;
import es.uvigo.esei.tfg.recipes.Recipe.CreateRecipeRequest;
import es.uvigo.esei.tfg.recipes.RecipeStep.UpdateRecipeStepRequest;
import es.uvigo.esei.tfg.recipes.RecipeStep.UpdateRecipeStepTranslationRequest;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeDetailResponse;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeSummaryResponse;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeSearchCriteria;
import es.uvigo.esei.tfg.recipes.Recipe.UpdateRecipeTranslationRequest;
import es.uvigo.esei.tfg.recipes.Recipe.UpdateVisibilityRequest;
import es.uvigo.esei.tfg.recipes.Recipe.Recipe;

/**
 * REST resource for managing recipes.
 */
@Secured
@Path("/recipes")
@Produces(MediaType.APPLICATION_JSON)
public class RecipeResource extends BaseResource {
	private final static Logger LOG = Logger.getLogger(RecipeResource.class.getName());
    private final static String DEFAULT_LOCALE = "en";

	private final RecipeManagementService recipeService;
    private final JwtUtil jwtUtil;

    /**
     * Constructs a new instance of {@link RecipeResource}.
     */
    public RecipeResource() {
        this.recipeService = new RecipeManagementService();
        this.jwtUtil = new JwtUtil();
    }

    RecipeResource(RecipeManagementService recipeService, JwtUtil jwtUtil) {
        this.recipeService = recipeService;
        this.jwtUtil = jwtUtil;
    }

//============     RECIPE ENDPOINTS     ============

    //============     CREATE     ============

    /**
     * Creates a new recipe.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param request The request body containing the recipe details.
     * @return A Response containing the created recipe details or an error message.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response add(
        @HeaderParam("Authorization") String authHeader,
        CreateRecipeRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = this.recipeService.createRecipe(request, username, request.getLocale());
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed creating recipe: " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data creating recipe: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error creating recipe", e);
            return internalServerError("Internal server error while creating recipe");
        } 
    }


    //============     READ     ============

    /**
     * Retrieves a recipe by its ID.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe to retrieve.
     * @param locale Optional query parameter to specify the locale for the recipe translation.
     * @return A Response containing the recipe details or an error message.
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
            RecipeDetailResponse response = this.recipeService.getRecipebyId(id, username, locale);
            return ok(response);

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid recipe id or access denied: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error getting recipe", e);
            return internalServerError("Internal server error while getting recipe");
        }
    }

    /**
     * Lists the public recipes, optionally searching and filtering them. All filters are combined with AND.
     * Repeatable parameters are sent repeated ({@code ingredient=3&ingredient=8}).
     *
     * @param locale Locale the recipes must be translated into. Required when any filter is used;
     *               without it every public recipe is returned with a translation fallback.
     * @param title Optional text contained in the recipe title (in that locale).
     * @param ingredients Optional ingredient IDs the recipe must contain (all of them).
     * @param excludedAllergens Optional allergen codes the recipe must not contain (e.g. GLUTEN).
     * @param maxTime Optional maximum total time in minutes (preparation + cooking + waiting).
     * @param difficulties Optional accepted difficulties (EASY, MEDIUM, HARD).
     * @param lunchbox If {@code true}, only lunchbox recipes are returned.
     * @return A Response containing a list of recipe summaries or an error message.
     */
    @GET
    public Response list(
        @QueryParam("locale") String locale,
        @QueryParam("title") String title,
        @QueryParam("ingredient") List<Long> ingredients,
        @QueryParam("excludeAllergen") List<String> excludedAllergens,
        @QueryParam("maxTime") Integer maxTime,
        @QueryParam("difficulty") List<String> difficulties,
        @QueryParam("lunchbox") Boolean lunchbox
    ) {
        try {
            final RecipeSearchCriteria criteria = new RecipeSearchCriteria(
                locale, title, ingredients, excludedAllergens, maxTime, difficulties, lunchbox
            );
            final List<RecipeSummaryResponse> response = this.recipeService.searchPublicRecipes(criteria);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Invalid recipe search: " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error listing recipes", e);
            return internalServerError("Internal server error while listing recipes");
        }
    }

    /**
     * Retrieves a list of recipes created by the authenticated user, optionally filtered by locale.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param locale Optional query parameter to specify the locale for the recipe translations.
     * @return A Response containing a list of recipe summaries or an error message.
     */
    @GET
    @Path("/my")
    public Response listMyRecipes(
        @HeaderParam("Authorization") String authHeader,
        @QueryParam("locale") String locale
    ) {
        List<RecipeSummaryResponse> response;
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            response = this.recipeService.getUserRecipes(username, locale);
            return ok(response);

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid token or user not found: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error listing user's recipes", e);
            return internalServerError("Internal server error while listing user's recipes");
        }
    }


    //============     UPDATE     ============

    /**
     * Updates an existing recipe (general fields + ingredients).
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe to update.
     * @param request The request object containing the updated recipe details.
     * @return A Response containing the updated recipe details or an error message.
     */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response update(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @QueryParam("locale") String locale,
        CreateRecipeRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = this.recipeService.updateRecipe(id, request, username, resolveLocale(locale));
            return ok(response);
        
        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed updating recipe: " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied updating recipe: " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error updating recipe", e);
            return internalServerError("Internal server error while updating recipe");
        }
    }

    /**
     * Updates the visibility of a recipe (public/private).
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe to update.
     * @param isPublic The new visibility status of the recipe (true for public, false for private).
     * @return A Response indicating success or containing an error message.
     */
    @PUT
    @Path("/{id}/visibility")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateVisibility(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        UpdateVisibilityRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            this.recipeService.updateVisibility(id, request.isPublic(), username);
            return ok();

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Access denied updating visibility for recipe: " + id, iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error updating recipe visibility " + id, e);
            return internalServerError("Internal server error while updating recipe visibility");
        }
    }


    //============     DELETE     ============

    /**
     * Deletes an existing recipe.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe to delete.
     * @return A Response indicating success or containing an error message.
     */
    @DELETE
    @Path("/{id}")  
    public Response delete(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            recipeService.deleteRecipe(id, username);
            return ok(id);

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Access denied deleting recipe: " + id, iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error deleting recipe " + id, e);
            return internalServerError("Internal server error while deleting recipe");
        }
    }

//============     TRANSLATION ENDPOINTS     ============

    //============     CREATE     ============

    /**
     * Adds a new translation to an existing recipe.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe to which the translation will be added.
     * @param request The request object containing the details of the translation to be added.
     * @return A Response indicating success or containing an error message.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{id}/translations")
    public Response addTranslation(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        AddRecipeTranslationRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = this.recipeService.addRecipeTranslation(id, request, username, request.getLocale());
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed adding translation for recipe " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied adding translation for recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error adding translation for recipe " + id, e);
            return internalServerError("Internal server error while adding translation for recipe");
        }
    }


    //============     UPDATE     ============

    /**
    * Updates an existing translation of a recipe.
    *
    * @param authHeader The Authorization header containing the JWT token.
    * @param id The ID of the recipe whose translation will be updated.
    * @param locale The locale of the translation to be updated.
    * @param request The request object containing the updated details of the translation.
    * @return A Response indicating success or containing an error message.
    */
    @PUT
    @Path("/{id}/translation/{locale}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateTranslation(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("locale") String locale,
        UpdateRecipeTranslationRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = this.recipeService.updateRecipeTranslation(id, locale, request, username);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed updating translation for recipe " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied updating translation for recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error updating translation for recipe " + id, e);
            return internalServerError("Internal server error while updating translation for recipe");
        }
    }


    //============     DELETE     ============

    /**
     * Deletes an existing translation of a recipe.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe whose translation will be deleted.
     * @param locale The locale of the translation to be deleted.
     * @return A Response indicating success or containing an error message.
     */
    @DELETE
    @Path("/{id}/translation/{locale}")
    public Response deleteTranslation(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("locale") String locale
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            recipeService.deleteRecipeTranslation(id, locale, username);
            return ok();

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed deleting translation for recipe " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Access denied deleting translation for recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error deleting translation for recipe " + id, e);
            return internalServerError("Internal server error while deleting translation for recipe");
        }
    }



//============     STEPS ENDPOINTS     ============

    //============     CREATE     ============

    /**
     * Adds a new step to an existing recipe.
     *
     * @param authHeader The Authorization header containing the JWT token.
     * @param id The ID of the recipe to which the step will be added.
     * @param request The request object containing the details of the step to be added.
     * @return A Response indicating success or containing an error message.
     */
    @POST
    @Path("/{id}/steps")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addStep(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        AddRecipeStepRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = recipeService.addRecipeStep(id, request, username, request.getLocale());
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed adding step for recipe " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied adding step for recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error adding step for recipe " + id, e);
            return internalServerError("Internal server error while adding step for recipe");
        }
    }


    //============     UPDATE     ============

    @PUT
    @Path("/{id}/steps/{stepId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateStep(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("stepId") long stepId,
        @QueryParam("locale") String locale,
        UpdateRecipeStepRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = recipeService.updateRecipeStep(id, stepId, request, username, locale);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed updating step " + stepId + " for recipe " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied updating step " + stepId + " for recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error updating step " + stepId + " for recipe " + id, e);
            return internalServerError("Internal server error while updating step for recipe");
        }
    }


    //============     DELETE     ============

    @DELETE
    @Path("/{id}/steps/{stepId}")
    public Response deleteStep(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("stepId") long stepId,
        @QueryParam("locale") String locale
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = recipeService.deleteRecipeStep(id, stepId, username, locale);
            return ok(response);

        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Access denied deleting step " + stepId + " for recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error deleting step " + stepId + " for recipe " + id, e);
            return internalServerError("Internal server error while deleting step for recipe");
        }
    }


//============     STEP TRANSLATIONS ENDPOINTS     ============

    //============     UPDATE     ============

    @PUT
    @Path("/{id}/steps/{stepId}/translation/{locale}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateStepTranslation(
        @HeaderParam("Authorization") String authHeader,
        @PathParam("id") long id,
        @PathParam("stepId") long stepId,
        @PathParam("locale") String locale,
        UpdateRecipeStepTranslationRequest request
    ) {
        try {
            String username = obtainUsernameFromAuthHeader(jwtUtil, authHeader);
            RecipeDetailResponse response = recipeService.updateRecipeStepTranslation(id, stepId, locale, request, username);
            return ok(response);

        } catch (ValidationException ve) {
            LOG.log(Level.FINE, "Validation failed updating translation for step " + stepId + " of recipe " + id + ": " + ve.getMessage(), ve);
            return badRequest(ve.getMessage());
        
        } catch (IllegalArgumentException iae) {
            LOG.log(Level.FINE, "Invalid data or access denied updating translation for step " + stepId + " of recipe " + id + ": " + iae.getMessage(), iae);
            return badRequest(iae.getMessage());
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error updating translation for step " + stepId + " of recipe " + id, e);
            return internalServerError("Internal server error while updating translation for step");
        }
    }

}
