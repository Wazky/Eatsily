package es.uvigo.esei.tfg.recipes.Recipe;
    
import java.util.List;

public class RecipeTranslationResponse {

    private String locale; // The locale of the returned translation
    private String title;
    private String description;

    public RecipeTranslationResponse() {}

    public RecipeTranslationResponse(String locale, String title, String description) {
        this.locale = locale;
        this.title = title;
        this.description = description;
    }

    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

}
