package es.uvigo.esei.tfg.catalog;

import es.uvigo.esei.tfg.common.rest.BaseResource;

import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.annotation.Generated;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

// DTOs
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryResponse;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientResponse;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitResponse;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenResponse;
// Entities
import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnit.UnitType;
import es.uvigo.esei.tfg.catalog.Allergen.Allergen;
// Exceptions
import es.uvigo.esei.tfg.common.exceptions.DAOException;
// Mappers
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientMapper;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryMapper;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitMapper;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenMapper;
// Repositories
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryRepository;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientRepository;
import es.uvigo.esei.tfg.catalog.MeasurementUnit.MeasurementUnitRepository;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenRepository;

// Utils
import es.uvigo.esei.tfg.common.security.Secured;


@Secured
@Path("/catalog")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogResource extends BaseResource {
    private final static Logger LOG = Logger.getLogger(CatalogResource.class.getName());
    
    private static final int DEFAULT_SERACH_LIMIT = 100;   // MOVE TO CONFIG OR CONSTANTS CLASS

    private final IngredientCategoryRepository ingredientCategoryRepository;
    private final IngredientRepository ingredientRepository;
    private final MeasurementUnitRepository measurementUnitRepository;
    private final AllergenRepository allergenRepository;

    public CatalogResource() {
        this.ingredientCategoryRepository = new IngredientCategoryRepository();
        this.ingredientRepository = new IngredientRepository();
        this.measurementUnitRepository = new MeasurementUnitRepository();
        this.allergenRepository = new AllergenRepository();
    }

    CatalogResource(
        IngredientCategoryRepository ingredientCategoryRepository,
        IngredientRepository ingredientRepository,
        MeasurementUnitRepository measurementUnitRepository,
        AllergenRepository allergenRepository
    ) {
        this.ingredientCategoryRepository = ingredientCategoryRepository;
        this.ingredientRepository = ingredientRepository;
        this.measurementUnitRepository = measurementUnitRepository;
        this.allergenRepository = allergenRepository;
    }

    @GET
    @Path("/categories")
    public Response listCategories(
        @QueryParam("locale") String locale
    ) {
        try {
            final String resolvedLocale = resolveLocale(locale);
            final List<IngredientCategory> categories = ingredientCategoryRepository.findAll(resolvedLocale);

            if (categories == null || categories.isEmpty()) {
                return notFound("No ingredient categories found");
            }

            final List<IngredientCategoryResponse> response = IngredientCategoryMapper.toResponseList(categories);
            return ok(response);

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error fetching ingredient categories", e);
            return internalServerError("Failed to fetch ingredient categories");
        }
    }    

    @GET
    @Path("/units")
    public Response listUnits(
        @QueryParam("locale") String locale,
        @QueryParam("type") String type 
    ) {
        try {
            final String resolvedLocale = resolveLocale(locale);
            final List<MeasurementUnit> units;

            if (type != null && !type.trim().isEmpty()) {
                try {
                    final UnitType unitType = UnitType.valueOf(type.toUpperCase());
                    units = measurementUnitRepository.findByType(unitType, resolvedLocale);

                } catch (IllegalArgumentException iae) {
                    LOG.log(Level.FINE, "Invalid unit type provided: " + type, iae);
                    return badRequest("Invalid unit type: " + type + ". Valid types are: VOLUME, WEIGHT, UNIT, OTHER");
                }
            } 
            else {
                units = measurementUnitRepository.findAll(resolvedLocale);
            }

            final List<MeasurementUnitResponse> response = MeasurementUnitMapper.toResponseList(units);
            return ok(response);
        
        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error fetching measurement units", e);
            return internalServerError("Failed to fetch measurement units");
        }
    }

    @GET
    @Path("/ingredients")
    public Response listIngredients(
        @QueryParam("locale") String locale,
        @QueryParam("pattern") String pattern
    ) {
        try {
            final String resolvedLocale = resolveLocale(locale);
            final List<Ingredient> ingredients;

            if (pattern != null && !pattern.trim().isEmpty()) {
                ingredients = ingredientRepository.searchByNameAndLocale(pattern, resolvedLocale, DEFAULT_SERACH_LIMIT);
            } else {
                ingredients = ingredientRepository.findAll(resolvedLocale);
            }

            final List<IngredientResponse> response = IngredientMapper.toResponseList(ingredients);
            return ok(response);

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error fetching ingredients", e);
            return internalServerError("Failed to fetch ingredients");
        }
    }

    @GET
    @Path("/allergens")
    public Response listAllergens(
        @QueryParam("locale") String locale
    ) {
        try {
            final String resolvedLocale = resolveLocale(locale);
            final List<Allergen> allergens = allergenRepository.findAll(resolvedLocale);

            if (allergens == null || allergens.isEmpty()) {
                return notFound("No allergens found");
            }

            final List<AllergenResponse> response = AllergenMapper.toResponseList(allergens);
            return ok(response);

        } catch (DAOException e) {
            LOG.log(Level.SEVERE, "Error fetching allergens", e);
            return internalServerError("Failed to fetch allergens");
        }
    }

}
