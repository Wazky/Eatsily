package es.uvigo.esei.tfg.library.Library;

/**
 * A DTO that represents a library, with the number of its recipes visible to the requester.
 * {@code containsRecipe} is only set when the list was asked for a specific recipe
 * ("save to library" dialog); otherwise it is null.
 */
public class LibraryResponse {

    private long id;
    private String name;
    private String description;
    private String icon;
    private String color;
    private boolean isPublic;
    private String ownerUsername;
    private int recipeCount;
    private Boolean containsRecipe;

    // Constructor needed for JSON conversion
    public LibraryResponse() {}

    public LibraryResponse(
        long id,
        String name,
        String description,
        String icon,
        String color,
        boolean isPublic,
        String ownerUsername,
        int recipeCount
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.isPublic = isPublic;
        this.ownerUsername = ownerUsername;
        this.recipeCount = recipeCount;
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

    public Boolean getContainsRecipe() { return containsRecipe; }
    public void setContainsRecipe(Boolean containsRecipe) { this.containsRecipe = containsRecipe; }
}