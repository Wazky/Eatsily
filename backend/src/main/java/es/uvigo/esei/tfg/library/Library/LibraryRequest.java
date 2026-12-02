package es.uvigo.esei.tfg.library.Library;

/**
 * Request body to create or update a library. An update replaces every field.
 */
public class LibraryRequest {

    private String name;
    private String description;
    private String icon;
    private String color;
    private boolean isPublic;

    // Constructor needed for JSON conversion
    public LibraryRequest() {}

    public LibraryRequest(String name, String description, String icon, String color, boolean isPublic) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.isPublic = isPublic;
    }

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
}