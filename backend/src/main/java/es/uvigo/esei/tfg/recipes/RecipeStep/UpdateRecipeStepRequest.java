package es.uvigo.esei.tfg.recipes.RecipeStep;

public class UpdateRecipeStepRequest {

    private Integer stepNumber;
    private String imagePath;
    private Integer durationMinutes;
    private String type; // "PREPARATION", "COOKING" or "WAIT"

    // Constructor needed for JSON conversion
    public UpdateRecipeStepRequest() {}

    public UpdateRecipeStepRequest(Integer stepNumber, String imagePath, Integer durationMinutes, String type) {
        this.stepNumber = stepNumber;
        this.imagePath  = imagePath;
        this.durationMinutes = durationMinutes;
        this.type = type;
    }

    public Integer getStepNumber() { return stepNumber; }
    public void setStepNumber(Integer stepNumber) { this.stepNumber = stepNumber; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}