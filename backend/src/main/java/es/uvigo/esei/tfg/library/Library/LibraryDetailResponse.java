package es.uvigo.esei.tfg.library.Library;

import java.util.List;

import es.uvigo.esei.tfg.recipes.Recipe.RecipeSummaryResponse;

/**
 * A DTO that represents a library with the summaries of its recipes visible to the requester,
 * newest added first.
 */
public class LibraryDetailResponse {

    private long id;
    private String name;
    private String description;
    private String icon;
    private String color;
    private boolean isPublic;
    private String ownerUsername;
    private int recipeCount;
    private List<RecipeSummaryResponse> recipes;

    // Constructor needed for JSON conversion
    public LibraryDetailResponse() {}

    public LibraryDetailResponse(
        long id,
        String name,
        String description,
        String icon,
        String color,
        boolean isPublic,
        String ownerUsername,
        int recipeCount,
        List<RecipeSummaryResponse> recipes
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.isPublic = isPublic;
        this.ownerUsername = ownerUsername;
        this.recipeCount = recipeCount;
        this.recipes = recipes;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }

    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }

    public int getRecipeCount() { return recipeCount; }
    public void setRecipeCount(int recipeCount) { this.recipeCount = recipeCount; }

    public List<RecipeSummaryResponse> getRecipes() { return recipes; }
    public void setRecipes(List<RecipeSummaryResponse> recipes) { this.recipes = recipes; }
}