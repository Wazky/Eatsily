package es.uvigo.esei.tfg.catalog.Allergen;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * Static mapper class for converting Allergen entities to DTOs.
 */
public class AllergenMapper {

    public AllergenMapper() {}

    public static AllergenResponse toResponse(Allergen allergen) {
        requireNonNull(allergen, "Allergen cannot be null");

        List<AllergenTranslationResponse> translationResponse = allergen.getTranslations()
            .stream()
            .map(AllergenMapper::toTranslationResponse)
            .collect(Collectors.toList());

        return new AllergenResponse(
            allergen.getId(),
            allergen.getCode(),
            translationResponse
        );
    }

    public static List<AllergenResponse> toResponseList(List<Allergen> allergens) {
        requireNonNull(allergens, "Allergen list cannot be null");

        return allergens.stream()
            .map(AllergenMapper::toResponse)
            .collect(Collectors.toList());
    }

    public static AllergenTranslationResponse toTranslationResponse(AllergenTranslation translation) {
        requireNonNull(translation, "Allergen translation cannot be null");

        return new AllergenTranslationResponse(
            translation.getLocale(),
            translation.getName()
        );
    }

}