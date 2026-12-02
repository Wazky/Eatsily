package es.uvigo.esei.tfg.library.Library;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;
import es.uvigo.esei.tfg.library.LibraryRecipe.LibraryRecipe;
import es.uvigo.esei.tfg.library.LibraryRecipe.LibraryRecipeDAO;

/**
 * Repository class for the {@link Library} entity.
 *
 * <p>Coordinates {@link LibraryDAO} and {@link LibraryRecipeDAO} so a library is exposed together
 * with its recipe memberships and its recipe count. Recipe counts and memberships are always
 * computed for a viewer, following the library visibility rule (public recipes, or recipes
 * authored by the viewer).</p>
 */
public class LibraryRepository extends BaseRepository {

    private final LibraryDAO libraryDAO;
    private final LibraryRecipeDAO libraryRecipeDAO;

    public LibraryRepository() {
        this(new LibraryDAO(), new LibraryRecipeDAO());
    }

    public LibraryRepository(LibraryDAO libraryDAO, LibraryRecipeDAO libraryRecipeDAO) {
        this.libraryDAO = requireNonNull(libraryDAO, "Library DAO cannot be null");
        this.libraryRecipeDAO = requireNonNull(libraryRecipeDAO, "Library recipe DAO cannot be null");
    }

    //============     READ     ============

    /**
     * Finds a {@link Library} by its identifier, with the number of recipes visible to the viewer.
     * Visibility of the library itself (private libraries of other users) is checked by the service.
     *
     * @param libraryId the identifier of the library.
     * @param viewerId the identifier of the user viewing the library.
     * @return the found {@link Library}.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if no library exists with the given id.
     */
    public Library findById(long libraryId, long viewerId)
    throws DAOException, IllegalArgumentException {
        final Library library = libraryDAO.get(libraryId);
        if (library == null) {
            throw new IllegalArgumentException("No library found with id: " + libraryId);
        }

        attachRecipeCounts(Collections.singletonList(library), viewerId);
        return library;
    }

    /**
     * Finds all the libraries (public and private) of a user, as seen by the user.
     *
     * @param userId the identifier of the owner.
     * @return the user's libraries with their recipe counts.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<Library> findByUserId(long userId)
    throws DAOException {
        final List<Library> libraries = libraryDAO.getByUserId(userId);
        attachRecipeCounts(libraries, userId);
        return libraries;
    }

    /**
     * Finds the public libraries of a user, as seen by another user (the viewer).
     *
     * @param userId the identifier of the owner.
     * @param viewerId the identifier of the user viewing the libraries.
     * @return the owner's public libraries with the recipe counts visible to the viewer.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<Library> findPublicByUserId(long userId, long viewerId)
    throws DAOException {
        final List<Library> libraries = libraryDAO.getPublicByUserId(userId);
        attachRecipeCounts(libraries, viewerId);
        return libraries;
    }

    //------------     Recipes of a library     ------------

    /**
     * Finds the recipe memberships of a library that are visible to the viewer, newest added first.
     *
     * @param libraryId the identifier of the library.
     * @param viewerId the identifier of the user viewing the library.
     * @return the visible memberships.
     * @throws DAOException if there is an error while accessing the database.
     */
    public List<LibraryRecipe> findVisibleRecipes(long libraryId, long viewerId)
    throws DAOException {
        return libraryRecipeDAO.getVisibleByLibraryId(libraryId, viewerId);
    }

    /**
     * Finds which libraries of a user contain a given recipe.
     *
     * @param recipeId the identifier of the recipe.
     * @param userId the identifier of the owner of the libraries.
     * @return the identifiers of the user's libraries that contain the recipe.
     * @throws DAOException if there is an error while accessing the database.
     */
    public Set<Long> findLibraryIdsContaining(long recipeId, long userId)
    throws DAOException {
        return libraryRecipeDAO.getLibraryIdsContaining(recipeId, userId);
    }

    //============     OWNERSHIP     ============

    /**
     * Checks if a user is the owner of a specific library.
     *
     * @param libraryId the identifier of the library to check.
     * @param userId the identifier of the user to check.
     * @return true if the user is the owner of the library, false otherwise.
     * @throws DAOException if there is an error while accessing the database.
     */
    public boolean isOwner(long libraryId, long userId)
    throws DAOException {
        return libraryDAO.isOwner(libraryId, userId);
    }

    //============     WRITE     ============

    /**
     * Saves a new library. A new library has no recipes.
     *
     * @param library the library to save.
     * @return the saved library, with its id set.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the library is invalid.
     */
    public Library save(Library library)
    throws DAOException, IllegalArgumentException {
        final Library persistedLibrary = libraryDAO.create(library);
        persistedLibrary.setRecipeCount(0);
        return persistedLibrary;
    }

    /**
     * Updates the editable data of a library (name, description, icon, color and visibility).
     *
     * @param library the library to update.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the library is invalid or does not exist.
     */
    public void update(Library library)
    throws DAOException, IllegalArgumentException {
        libraryDAO.update(library);
    }

    /**
     * Adds a recipe to a library. Adding it twice has no effect.
     *
     * @param libraryId the identifier of the library.
     * @param recipeId the identifier of the recipe.
     * @return the membership.
     * @throws DAOException if there is an error while accessing the database (including a nonexistent library or recipe).
     */
    public LibraryRecipe addRecipe(long libraryId, long recipeId)
    throws DAOException {
        return libraryRecipeDAO.add(new LibraryRecipe(libraryId, recipeId));
    }

    //============     DELETE     ============

    /**
     * Deletes a library. Its memberships are removed by {@code ON DELETE CASCADE};
     * the recipes are not touched.
     *
     * @param libraryId the identifier of the library to delete.
     * @throws DAOException if there is an error while accessing the database.
     * @throws IllegalArgumentException if the library does not exist.
     */
    public void delete(long libraryId)
    throws DAOException, IllegalArgumentException {
        libraryDAO.delete(libraryId);
    }

    /**
     * Removes a recipe from a library. Removing a recipe that is not in the library has no effect.
     *
     * @param libraryId the identifier of the library.
     * @param recipeId the identifier of the recipe.
     * @return true if the recipe was in the library, false otherwise.
     * @throws DAOException if there is an error while accessing the database.
     */
    public boolean removeRecipe(long libraryId, long recipeId)
    throws DAOException {
        return libraryRecipeDAO.remove(libraryId, recipeId);
    }

    //============     INTERNAL HELPERS     ============

    /**
     * Attaches to each library the number of its recipes visible to the viewer, in a single query.
     *
     * @param libraries the libraries to attach the counts to.
     * @param viewerId the identifier of the user viewing the libraries.
     * @throws DAOException if an error occurs while counting.
     */
    private void attachRecipeCounts(List<Library> libraries, long viewerId)
    throws DAOException {
        if (libraries == null || libraries.isEmpty()) return;

        final List<Long> ids = new ArrayList<>();
        for (Library library : libraries) ids.add(library.getId());

        final Map<Long, Integer> countsByLibraryId = libraryRecipeDAO.countVisibleByLibraryIds(ids, viewerId);
        for (Library library : libraries) {
            library.setRecipeCount(countsByLibraryId.getOrDefault(library.getId(), 0));
        }
    }

}