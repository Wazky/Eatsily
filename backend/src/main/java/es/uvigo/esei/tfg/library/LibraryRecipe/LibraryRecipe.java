package es.uvigo.esei.tfg.library.LibraryRecipe;

import java.time.LocalDateTime;

/**
 * Membership of a recipe in a library (one row of {@code library_recipes}).
 */
public class LibraryRecipe {

    private long libraryId;
    private long recipeId;
    private LocalDateTime addedAt;

    // Constructor needed for the JSON conversion
    public LibraryRecipe() {}

    /**
     * Constructs a new instance of {@link LibraryRecipe}.
     *
     * @param libraryId identifier of the library.
     * @param recipeId  identifier of the recipe.
     */
    public LibraryRecipe(long libraryId, long recipeId) {
        this.libraryId = libraryId;
        this.recipeId = recipeId;
    }

    // Getters and setters

    // Library id
    public long getLibraryId() { return libraryId; }
    public void setLibraryId(long libraryId) { this.libraryId = libraryId; }

    // Recipe id
    public long getRecipeId() { return recipeId; }
    public void setRecipeId(long recipeId) { this.recipeId = recipeId; }

    // Added at
    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }

    // hashCode and equals based on (libraryId, recipeId)

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Long.hashCode(libraryId);
        result = prime * result + Long.hashCode(recipeId);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof LibraryRecipe))
            return false;
        LibraryRecipe other = (LibraryRecipe) obj;
        return libraryId == other.libraryId && recipeId == other.recipeId;
    }

    // toString method
    @Override
    public String toString() {
        return "LibraryRecipe {libraryId=" + libraryId + ", recipeId=" + recipeId + ", addedAt=" + addedAt + "}";
    }
}