package es.uvigo.esei.tfg.recipes.RecipeStep;

public class RecipeStepRequest {
    
    private Integer stepNumber;
    private String title;
    private String description;
    private Integer durationMinutes;
    private String type; // "PREPARATION", "COOKING" or "WAIT"
    private String imagePath;

    // Constructor needed for JSON conversion
    public RecipeStepRequest() {}

    public RecipeStepRequest(
        Integer stepNumber,
        String title,
        String description,
        Integer durationMinutes,
        String type,
        String imagePath
    ) {
        this.stepNumber = stepNumber;
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.type = type;
        this.imagePath = imagePath;
    }

    // Getters and setters

    public Integer getStepNumber() { return stepNumber; }
    public void setStepNumber(Integer stepNumber) { this.stepNumber = stepNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

}
