package es.uvigo.esei.tfg.recipes.Recipe;

public class UpdateVisibilityRequest {

    private boolean isPublic;

    // Constructor needed for JSON conversion
    public UpdateVisibilityRequest() {}

    public UpdateVisibilityRequest(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }

}