package es.uvigo.esei.tfg.catalog.MeasurementUnit;

import java.util.List;
import java.util.stream.Collectors;

import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitResponse;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitTranslationResponse;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitTranslation;

import static java.util.Objects.requireNonNull;

/**
 * Static mapper class for converting MeasurementUnit entities to DTOs and vice versa.
 */
public class MeasurementUnitMapper {
    
    private MeasurementUnitMapper() {}

    public static MeasurementUnitResponse toResponse(MeasurementUnit unit) {
        requireNonNull(unit, "Measurement unit cannot be null");    

        List<MeasurementUnitTranslationResponse> translationResponse = unit.getTranslations()
            .stream()
            .map(MeasurementUnitMapper::toTranslationResponse)
            .collect(Collectors.toList());
        
        return new MeasurementUnitResponse(
            unit.getId(),
            unit.getAbbreviation(),
            unit.getType().name(),
            translationResponse
        );
    }

    public static List<MeasurementUnitResponse> toResponseList(List<MeasurementUnit> units) {
        requireNonNull(units, "Measurement unit list cannot be null");

        return units.stream()
            .map(MeasurementUnitMapper::toResponse)
            .collect(Collectors.toList());
    }

    public static MeasurementUnitTranslationResponse toTranslationResponse(MeasurementUnitTranslation translation) {
        requireNonNull(translation, "Measurement unit translation cannot be null");

        return new MeasurementUnitTranslationResponse(
            translation.getLocale(),
            translation.getName()
        );
    }
    
}
