package es.uvigo.esei.tfg.recipes.RecipeStep;

public class RecipeStepResponse {
    
    private long id;
    private int stepNumber;
    private String title;
    private String description;
    private int durationMinutes;
    private String type;
    private String imagePath;

    // Constructor needed for JSON conversion
    public RecipeStepResponse() {}

    public RecipeStepResponse(
        long id,
        int stepNumber,
        String title,
        String description,
        int durationMinutes,
        String type,
        String imagePath
    ) {
        this.id = id;
        this.stepNumber = stepNumber;
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.type = type;
        this.imagePath = imagePath;
    }

    // Getters and setters

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getStepNumber() { return stepNumber; }
    public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

}
