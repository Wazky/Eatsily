package es.uvigo.esei.tfg.library.Library;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import es.uvigo.esei.tfg.recipes.Recipe.RecipeSummaryResponse;
import es.uvigo.esei.tfg.user.User.User;

/**
 * Converts between {@link Library} entities and their request/response DTOs.
 * Expects the request to be already validated and normalized by the service.
 */
public final class LibraryMapper {

    private LibraryMapper() {}

    public static Library toEntity(LibraryRequest request, User owner) {
        final Library library = new Library(0, owner, request.getName(), request.getIcon(), request.getColor());
        library.setDescription(request.getDescription());
        library.setPublic(request.isPublic());
        return library;
    }

    /**
     * Copies the editable fields of the request onto an existing library (id and owner are kept).
     */
    public static void applyRequest(LibraryRequest request, Library library) {
        library.setName(request.getName());
        library.setDescription(request.getDescription());
        library.setIcon(request.getIcon());
        library.setColor(request.getColor());
        library.setPublic(request.isPublic());
    }

    public static LibraryResponse toResponse(Library library) {
        final String ownerUsername = library.getUser() != null ? library.getUser().getUsername() : null;
        return new LibraryResponse(
            library.getId(),
            library.getName(),
            library.getDescription(),
            library.getIcon(),
            library.getColor(),
            library.isPublic(),
            ownerUsername,
            library.getRecipeCount()
        );
    }

    public static List<LibraryResponse> toResponseList(List<Library> libraries) {
        final List<LibraryResponse> responses = new ArrayList<>();
        for (Library library : libraries) {
            responses.add(toResponse(library));
        }
        return responses;
    }

    /**
     * Same as {@link #toResponseList(List)}, also setting {@code containsRecipe} on every library.
     *
     * @param containingIds the IDs of the libraries that contain the recipe.
     */
    public static List<LibraryResponse> toResponseList(List<Library> libraries, Set<Long> containingIds) {
        final List<LibraryResponse> responses = toResponseList(libraries);
        for (LibraryResponse response : responses) {
            response.setContainsRecipe(containingIds.contains(response.getId()));
        }
        return responses;
    }

    public static LibraryDetailResponse toDetailResponse(Library library, List<RecipeSummaryResponse> recipes) {
        final String ownerUsername = library.getUser() != null ? library.getUser().getUsername() : null;
        return new LibraryDetailResponse(
            library.getId(),
            library.getName(),
            library.getDescription(),
            library.getIcon(),
            library.getColor(),
            library.isPublic(),
            ownerUsername,
            library.getRecipeCount(),
            recipes
        );
    }
}