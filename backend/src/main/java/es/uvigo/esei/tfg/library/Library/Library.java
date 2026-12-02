package es.uvigo.esei.tfg.library.Library;

import java.time.LocalDateTime;

import es.uvigo.esei.tfg.user.User.User;

public class Library {

    private long id;
    private User user;
    private String name;
    private String description;     // nullable
    private String icon;            // key from a fixed list, not a CSS class
    private String color;           // key from a fixed list, not a hex value
    private boolean isPublic;       // false by default
    private int recipeCount;        // derived from library_recipes (visible ones only), not persisted
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor needed for the JSON conversion
    public Library() {}

    public Library(long id) {
        this.id = id;
    }

    /**
     * Constructs a new instance of {@link Library} with mandatory fields only.
     *
     * @param id    identifier of the library.
     * @param user  owner of the library.
     * @param name  name of the library.
     * @param icon  icon key of the library.
     * @param color color key of the library.
     */
    public Library(long id, User user, String name, String icon, String color) {
        this.id = id;
        this.user = user;
        this.name = name;
        this.icon = icon;
        this.color = color;
        this.isPublic = false;
    }

    // Getters and setters

    // Id
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    // User
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // Name
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Description
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // Icon
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    // Color
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    // Is public
    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }

    // Recipe count
    public int getRecipeCount() { return recipeCount; }
    public void setRecipeCount(int recipeCount) { this.recipeCount = recipeCount; }

    // Created at
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Updated at
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // hashCode and equals based on id

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Library))
            return false;
        Library other = (Library) obj;
        return id == other.id;
    }

    // toString method
    @Override
    public String toString() {
        return "Library {id=" + id + ", name=" + name + ", icon=" + icon + ", color=" + color
            + ", isPublic=" + isPublic + ", recipeCount=" + recipeCount + "}";
    }
}