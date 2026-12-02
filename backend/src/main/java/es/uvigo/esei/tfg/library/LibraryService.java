package es.uvigo.esei.tfg.library;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.exceptions.NotFoundException;
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.library.Library.Library;
import es.uvigo.esei.tfg.library.Library.LibraryAppearance;
import es.uvigo.esei.tfg.library.Library.LibraryDetailResponse;
import es.uvigo.esei.tfg.library.Library.LibraryMapper;
import es.uvigo.esei.tfg.library.Library.LibraryRepository;
import es.uvigo.esei.tfg.library.Library.LibraryRequest;
import es.uvigo.esei.tfg.library.Library.LibraryResponse;
import es.uvigo.esei.tfg.library.LibraryRecipe.LibraryRecipe;
import es.uvigo.esei.tfg.recipes.RecipeManagementService;
import es.uvigo.esei.tfg.recipes.Recipe.RecipeSummaryResponse;
import es.uvigo.esei.tfg.user.User.User;
import es.uvigo.esei.tfg.user.User.UsersDAO;

public class LibraryService {

    private static final int NAME_MAX_LENGTH = 60;
    private static final int DESCRIPTION_MAX_LENGTH = 500;

    private final LibraryRepository libraryRepository;
    private final RecipeManagementService recipeService;
    private final UsersDAO usersDAO;

    public LibraryService() {
        this(new LibraryRepository(), new RecipeManagementService(), new UsersDAO());
    }

    public LibraryService(LibraryRepository libraryRepository, RecipeManagementService recipeService, UsersDAO usersDAO) {
        this.libraryRepository = libraryRepository;
        this.recipeService = recipeService;
        this.usersDAO = usersDAO;
    }

    //============     CREATE     ============

    public LibraryResponse createLibrary(LibraryRequest request, String username)
    throws ValidationException, DAOException, IllegalArgumentException {
        normalizeAndValidate(request);

        final User user = usersDAO.getByUsername(username);
        final Library library = libraryRepository.save(LibraryMapper.toEntity(request, user));
        return LibraryMapper.toResponse(library);
    }

    /**
     * Adds a recipe to a library of the user. The recipe must be visible to the user
     * (public or authored by them). Adding it twice has no effect.
     *
     * @return the library with its updated recipe count.
     */
    public LibraryResponse addRecipe(long libraryId, long recipeId, String username)
    throws NotFoundException, DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        findOwnedLibrary(libraryId, user);

        if (!recipeService.isVisibleTo(recipeId, user.getId())) {
            throw new IllegalArgumentException("Recipe not found");
        }

        libraryRepository.addRecipe(libraryId, recipeId);
        return LibraryMapper.toResponse(libraryRepository.findById(libraryId, user.getId()));
    }

    //============     READ     ============

    /**
     * Lists all the libraries of the user. If recipeId is given, every library also tells
     * whether it contains that recipe.
     */
    public List<LibraryResponse> getUserLibraries(String username, Long recipeId)
    throws DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        final List<Library> libraries = libraryRepository.findByUserId(user.getId());

        if (recipeId == null) {
            return LibraryMapper.toResponseList(libraries);
        }
        final Set<Long> containingIds = libraryRepository.findLibraryIdsContaining(recipeId, user.getId());
        return LibraryMapper.toResponseList(libraries, containingIds);
    }

    /**
     * Lists the public libraries of another user (or of the requester, seen as others see them).
     *
     * @throws ValidationException if ownerUsername is blank.
     * @throws NotFoundException if no user exists with ownerUsername.
     */
    public List<LibraryResponse> getPublicLibraries(String ownerUsername, String username)
    throws ValidationException, NotFoundException, DAOException, IllegalArgumentException {
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            throw new ValidationException("Owner username is required");
        }

        final User viewer = usersDAO.getByUsername(username);
        final User owner;
        try {
            owner = usersDAO.getByUsername(ownerUsername.trim());
        } catch (IllegalArgumentException notFound) {
            throw new NotFoundException("No user found with username: " + ownerUsername);
        }

        return LibraryMapper.toResponseList(libraryRepository.findPublicByUserId(owner.getId(), viewer.getId()));
    }

    /**
     * Returns a library with the summaries of its recipes visible to the user, newest added first,
     * translated into the locale or a fallback.
     */
    public LibraryDetailResponse getLibrary(long libraryId, String username, String locale)
    throws NotFoundException, DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        final Library library = findVisibleLibrary(libraryId, user);

        final List<Long> recipeIds = new ArrayList<>();
        for (LibraryRecipe libraryRecipe : libraryRepository.findVisibleRecipes(libraryId, user.getId())) {
            recipeIds.add(libraryRecipe.getRecipeId());
        }
        final List<RecipeSummaryResponse> recipes = recipeService.getRecipeSummaries(recipeIds, locale);

        return LibraryMapper.toDetailResponse(library, recipes);
    }

    //============     UPDATE     ============

    public LibraryResponse updateLibrary(long libraryId, LibraryRequest request, String username)
    throws ValidationException, NotFoundException, DAOException, IllegalArgumentException {
        normalizeAndValidate(request);

        final User user = usersDAO.getByUsername(username);
        final Library library = findOwnedLibrary(libraryId, user);

        LibraryMapper.applyRequest(request, library);
        libraryRepository.update(library);
        return LibraryMapper.toResponse(library);
    }

    //============     DELETE     ============

    public void deleteLibrary(long libraryId, String username)
    throws NotFoundException, DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        findOwnedLibrary(libraryId, user);
        libraryRepository.delete(libraryId);
    }

    /**
     * Removes a recipe from a library of the user. Removing a recipe that is not in it has no effect.
     *
     * @return the library with its updated recipe count.
     */
    public LibraryResponse removeRecipe(long libraryId, long recipeId, String username)
    throws NotFoundException, DAOException, IllegalArgumentException {
        final User user = usersDAO.getByUsername(username);
        findOwnedLibrary(libraryId, user);

        libraryRepository.removeRecipe(libraryId, recipeId);
        return LibraryMapper.toResponse(libraryRepository.findById(libraryId, user.getId()));
    }

    //============     ACCESS     ============

    /**
     * Returns the library if the user can see it: it exists and it is public or owned by the user.
     *
     * @throws NotFoundException if it does not exist or it is another user's private library.
     */
    private Library findVisibleLibrary(long libraryId, User user)
    throws NotFoundException, DAOException {
        final Library library;
        try {
            library = libraryRepository.findById(libraryId, user.getId());
        } catch (IllegalArgumentException notFound) {
            throw new NotFoundException("No library found with id: " + libraryId);
        }

        if (!library.isPublic() && library.getUser().getId() != user.getId()) {
            throw new NotFoundException("No library found with id: " + libraryId);
        }
        return library;
    }

    /**
     * Returns the library if the user is its owner.
     *
     * @throws NotFoundException if the user cannot see it.
     * @throws IllegalArgumentException if the user can see it but is not the owner.
     */
    private Library findOwnedLibrary(long libraryId, User user)
    throws NotFoundException, DAOException, IllegalArgumentException {
        final Library library = findVisibleLibrary(libraryId, user);
        if (library.getUser().getId() != user.getId()) {
            throw new IllegalArgumentException("User is not the owner of the library");
        }
        return library;
    }

    //============     VALIDATION     ============

    /**
     * Trims the text fields, turns a blank description into null, applies the default icon
     * and color when they are missing, and validates the result.
     */
    private void normalizeAndValidate(LibraryRequest request)
    throws ValidationException {
        if (request == null) throw new ValidationException("Request cannot be null");

        final String name = request.getName() == null ? "" : request.getName().trim();
        if (name.isEmpty()) throw new ValidationException("Library name is required");
        if (name.length() > NAME_MAX_LENGTH) throw new ValidationException("Library name cannot exceed " + NAME_MAX_LENGTH + " characters");
        request.setName(name);

        final String description = request.getDescription() == null ? "" : request.getDescription().trim();
        if (description.length() > DESCRIPTION_MAX_LENGTH) throw new ValidationException("Library description cannot exceed " + DESCRIPTION_MAX_LENGTH + " characters");
        request.setDescription(description.isEmpty() ? null : description);

        if (request.getIcon() == null || request.getIcon().trim().isEmpty()) request.setIcon(LibraryAppearance.DEFAULT_ICON);
        if (!LibraryAppearance.isValidIcon(request.getIcon())) throw new ValidationException("Invalid library icon: " + request.getIcon() + ". Valid icons are: " + LibraryAppearance.ICONS);

        if (request.getColor() == null || request.getColor().trim().isEmpty()) request.setColor(LibraryAppearance.DEFAULT_COLOR);
        if (!LibraryAppearance.isValidColor(request.getColor())) throw new ValidationException("Invalid library color: " + request.getColor() + ". Valid colors are: " + LibraryAppearance.COLORS);
    }
}