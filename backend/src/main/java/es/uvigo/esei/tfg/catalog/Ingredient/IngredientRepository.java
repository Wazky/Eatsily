package es.uvigo.esei.tfg.catalog.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Map;
import java.util.Set;


import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientTranslation;
import es.uvigo.esei.tfg.catalog.Allergen.Allergen;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.exceptions.ValidationException;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientDAO;
import es.uvigo.esei.tfg.catalog.Ingredient.IngredientTranslationDAO;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryRepository;
import es.uvigo.esei.tfg.catalog.Allergen.AllergenRepository;



import static java.util.Objects.requireNonNull;

/**
 * Repository for {@link Ingredient} domain objects.
 */
public class IngredientRepository extends BaseRepository {
    private static final Logger LOG = Logger.getLogger(IngredientRepository.class.getName());

    private final IngredientDAO ingredientDAO;
    private final IngredientTranslationDAO ingredientTranslationDAO;
    private final IngredientCategoryRepository ingredientCategoryRepository;
    private final AllergenRepository allergenRepository;

    public IngredientRepository() {
        this(new IngredientDAO(), new IngredientTranslationDAO(), new IngredientCategoryRepository(), new AllergenRepository());
    }

    public IngredientRepository(
        IngredientDAO ingredientDAO,
        IngredientTranslationDAO ingredientTranslationDAO,
        IngredientCategoryRepository ingredientCategoryRepository,
        AllergenRepository allergenRepository
    ) {
        this.ingredientDAO = requireNonNull(ingredientDAO, "IngredientDAO cannot be null");
        this.ingredientTranslationDAO = requireNonNull(ingredientTranslationDAO, "IngredientTranslationDAO cannot be null");
        this.ingredientCategoryRepository = requireNonNull(ingredientCategoryRepository, "IngredientCategoryRepository cannot be null");
        this.allergenRepository = requireNonNull(allergenRepository, "AllergenRepository cannot be null");
    }

    //============     READ     ============

    public Ingredient findById(long id)
    throws DAOException, ValidationException, IllegalArgumentException {
        return findById(id, null);    
    }

    /**
     * Finds an ingredient by its ID and locale.
     *
     * @param id the ID of the ingredient to find.
     * @param locale the locale of the translation to find.
     * @return the ingredient with the specified ID and translation for the given locale.
     * @throws DAOException if an error occurs while fetching the ingredient.
     * @throws ValidationException if the provided ID or locale is invalid.
     */
    public Ingredient findById(long id, String locale)
    throws DAOException, ValidationException {
        final Ingredient ingredient = ingredientDAO.get(id);
        final List<IngredientTranslation> translations = ingredientTranslationDAO.listByIngredientId(id);
        
        try {
            if (locale == null) {
                translations.addAll(ingredientTranslationDAO.listByIngredientId(id));
            } else {
                translations.add(ingredientTranslationDAO.get(id, locale));
            }
        } catch (IllegalArgumentException e) {
            LOG.log(Level.SEVERE, "Ingredient translation not found for ingredient id " + id + " and locale " + locale, e);
            throw new ValidationException("Ingredient with id " + id + " and locale " + locale + " does not exist");
        }

        ingredient.setTranslations(translations);

        final List<Allergen> allergens = allergenRepository.findByIngredientIds(Collections.singleton(id), locale).get(id);
        ingredient.setAllergens(allergens != null ? allergens : new ArrayList<>());

        return ingredient;
    }

    /**
     * Finds the ingredients with the provided ids, including all their translations.
     *
     * @param ids the ids of the ingredients to find.
     * @return a map of the found ingredients with their ids as keys, and all their translations. If no ingredient is found with a given id, that id will be ignored and no exception will be thrown.
     * @throws DAOException if an error happens while fetching the ingredients.
     */
    public Map<Long, Ingredient> findByIds(Collection <Long> ids, String locale)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedHashMap<>();

        final Set<Long> uniqueIds = new HashSet<>(ids); // Remove duplicates

        final List<Ingredient> ingredients = ingredientDAO.getByIds(uniqueIds, locale);
        if (ingredients.isEmpty()) return new LinkedHashMap<>();

        final Map<Long, Ingredient> ingredientsById = new LinkedHashMap<>();
        for (Long id: ids) {
            for (Ingredient ingredient : ingredients) {
                if (ingredient.getId() == id && !ingredientsById.containsKey(id)) {
                    ingredient.setTranslations(new ArrayList<>());
                    ingredientsById.put(id, ingredient);
                }
            }
        }

        final List<IngredientTranslation> translations = ingredientTranslationDAO.listByIngredientIds(uniqueIds, locale);
        for (IngredientTranslation translation : translations) {
            final Ingredient ingredient = ingredientsById.get(translation.getIngredientId());
            if (ingredient != null) {
                ingredient.getTranslations().add(translation);
            }
        }

        final Map<Long, List<Allergen>> allergensByIngredientId = allergenRepository.findByIngredientIds(ingredientsById.keySet(), locale);
        for (Map.Entry<Long, Ingredient> entry : ingredientsById.entrySet()) {
            final List<Allergen> allergens = allergensByIngredientId.get(entry.getKey());
            entry.getValue().setAllergens(allergens != null ? allergens : new ArrayList<>());
        }

        return ingredientsById;
    }

    /**
     * Finds the ingredients with the provided ids, including all their translations and their categories.
     *
     * @param ids the ids of the ingredients to find.
     * @return a map of the found ingredients with their ids as keys, and all their translations and categories. If no ingredient is found with a given id, that id will be ignored and no exception will be thrown.
     * @throws DAOException if an error happens while fetching the ingredients.
     */
    public Map<Long, Ingredient> findByIdsWithCategory(Collection <Long> ids, String locale)
    throws DAOException {
        final Map<Long, Ingredient> ingredientsById = findByIds(ids, locale);
        if (ingredientsById.isEmpty()) return new LinkedHashMap<>();

        final Set<Long> categoryIds = new HashSet<>();
        for(Ingredient ingredient : ingredientsById.values()) {
            final IngredientCategory categoryStub = ingredient.getCategory();
            if (categoryStub != null && categoryStub.getId() > 0) {
                categoryIds.add(categoryStub.getId());
            }
        }

        if (categoryIds.isEmpty()) return ingredientsById;

        final Map<Long, IngredientCategory> ingredientCategoriesById = ingredientCategoryRepository.findByIds(categoryIds, locale);
        for (Ingredient ingredient : ingredientsById.values()) {
            final IngredientCategory ingredientCategoryStub = ingredient.getCategory();
            
            if (ingredientCategoryStub == null || ingredientCategoryStub.getId() <= 0) continue;
            
            final IngredientCategory ingredientCategoryHydrated = ingredientCategoriesById.get(ingredientCategoryStub.getId());
            if (ingredientCategoryHydrated != null) {
                ingredient.setCategory(ingredientCategoryHydrated);
            }
        }

        return ingredientsById;
    }

    /**
     * Finds all the ingredients in the database, including all their translations for all locales.
     * 
     * @return a list of all the ingredients in the database, with all their translations for all locales.
     * @throws DAOException if an error occurs while fetching the ingredients.
     */
    public List<Ingredient> findAll()
    throws DAOException {
        return findAll(null);
    }

    /**
     * Finds all the ingredients in the database, optionally filtering by locale. If a locale is provided, only the translations for that locale will be included in the returned ingredients. If no locale is provided, all the translations for each ingredient will be included.
     * Ingredients without a translation in the given locale are still returned, with an empty translations list (same behaviour as {@link #findByIds}).
     *
     * @param locale the locale to filter the ingredient translations. If {@code null}, all translations will be included.
     * @return a list of all the ingredients in the database, with their translations filtered by the provided locale if applicable.
     * @throws DAOException if an error occurs while fetching the ingredients.
     */
    public List<Ingredient> findAll(String locale)
    throws DAOException {
        final List<Ingredient> ingredients = ingredientDAO.list();

        if (ingredients.isEmpty()) return ingredients;

        final Map<Long, Ingredient> ingredientsById = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients) {
            ingredient.setTranslations(new ArrayList<>());
            ingredientsById.put(ingredient.getId(), ingredient);
        }
        final Set<Long> ingredientIds = ingredientsById.keySet();
        
        final List<IngredientTranslation> translations = ingredientTranslationDAO.listByIngredientIds(ingredientIds, locale);
        for (IngredientTranslation translation : translations) {
            final Ingredient ingredient = ingredientsById.get(translation.getIngredientId());
            if (ingredient != null) {
                ingredient.getTranslations().add(translation);
            }
        }

        final Map<Long, List<Allergen>> allergensByIngredientId = allergenRepository.findByIngredientIds(ingredientIds, locale);
        for (Ingredient ingredient : ingredients) {
            final List<Allergen> allergens = allergensByIngredientId.get(ingredient.getId());
            ingredient.setAllergens(allergens != null ? allergens : new ArrayList<>());
        }

        return ingredients;
    }

        /**
     * Retrieves an ingredient by its name and locale.
     * 
     * @param name the name of the ingredient to retrieve.
     * @param locale the locale of the translation to retrieve. If {@code null}, any translation will be accepted.
     * @return a {@link Ingredient} entity representing the retrieved ingredient.
     * @throws DAOException if an error happens while retrieving the ingredient.
     * @throws IllegalArgumentException if no ingredient exists with the provided name and locale, or if the name is null or blank.
     */
    public Ingredient getByNameAndLocale(String name, String locale)
    throws DAOException, IllegalArgumentException {
        final Ingredient ingredient = ingredientDAO.getByName(name, locale);

        final List<Allergen> allergens = allergenRepository.findByIngredientIds(Collections.singleton(ingredient.getId()), locale).get(ingredient.getId());
        ingredient.setAllergens(allergens != null ? allergens : new ArrayList<>());

        return ingredient;
    }

    /**
     * Searches for ingredients by name pattern and locale.
     * 
     * @param pattern the name pattern to search for.
     * @param locale the locale of the translation to consider. 
     * @param limit the maximum number of results to return. If negative, no limit is applied.
     * @return a list of {@link Ingredient} entities matching the search criteria.
     * @throws DAOException if an error happens while searching for ingredients.
     * @throws IllegalArgumentException if the pattern or locale is null or blank.
     */
    public List<Ingredient> searchByNameAndLocale(String pattern, String locale, int limit)
    throws DAOException, IllegalArgumentException {
        final List<Ingredient> ingredients = ingredientDAO.searchByNameAndLocale(pattern, locale, limit);
        if (ingredients.isEmpty()) return ingredients;

        final Set<Long> ingredientIds = new HashSet<>();
        for (Ingredient ingredient : ingredients) {
            ingredientIds.add(ingredient.getId());
        }

        final Map<Long, List<Allergen>> allergensByIngredientId = allergenRepository.findByIngredientIds(ingredientIds, locale);
        for (Ingredient ingredient : ingredients) {
            final List<Allergen> allergens = allergensByIngredientId.get(ingredient.getId());
            ingredient.setAllergens(allergens != null ? allergens : new ArrayList<>());
        }

        return ingredients;
    }

    //============     WRITE     ============

    /**
     * Saves a new ingredient in the database. The provided ingredient must have at least one translation, 
     * and all the translations must have the locale and name fields with valid values. 
     * The generated id of the new ingredient will be automatically set to all the translations of the ingredient.
     * 
     * @param ingredient the ingredient to save. Can't be {@code null}. 
     * Must have at least one translation, and all the translations must have the locale and name fields with valid values.
     * @return a {@link Ingredient} entity representing the persisted ingredient.
     * @throws DAOException if an error happens while saving the new ingredient.
     * @throws IllegalArgumentException if the provided ingredient is {@code null}, has no translations, 
     * has any translation with invalid locale or name, or if any of its required fields are {@code null} or empty.
     */
    public Ingredient save(Ingredient ingredient)
    throws DAOException, IllegalArgumentException {
        requireNonNull(ingredient, "Ingredient cannot be null");

        Connection conn = null;
        try {
            conn = ingredientDAO.getConnection(null);
            conn.setAutoCommit(false);

            Ingredient persistedIngredient = ingredientDAO.create(ingredient, conn);
            for (IngredientTranslation translation : ingredient.getTranslations()) {
                translation.setIngredientId(persistedIngredient.getId());
                ingredientTranslationDAO.create(translation, conn);    
            }

            conn.commit();
            LOG.info("Ingredient saved successfully");

            return persistedIngredient;
        
        } catch (SQLException |DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    /**
     * Updates an existing ingredient in the database. The provided ingredient must have a valid id that exists in the database, and at least one translation with valid locale and name fields. The ingredient will be updated with the new values, and the translations will be updated or created as needed. The generated id of the ingredient will be automatically set to all the translations of the ingredient.
     * 
     * @param ingredient the ingredient to update. Can't be {@code null}. Must have a valid id that exists in the database, and at least one translation with valid locale and name fields.
     * @return a {@link Ingredient} entity representing the updated ingredient.
     * @throws DAOException if an error happens while updating the ingredient.
     * @throws IllegalArgumentException if the provided ingredient is {@code null}, has no translations, has any translation with invalid locale or name, has any required field that is {@code null} or empty, or if no ingredient exists with the provided id.
     */
    public Ingredient update(Ingredient ingredient)
    throws DAOException, IllegalArgumentException {
        requireNonNull(ingredient, "Ingredient cannot be null");
        
        Connection conn = null;
        try {
            conn = ingredientDAO.getConnection(null);
            conn.setAutoCommit(false);

            ingredientDAO.update(ingredient, conn);

            // Existing translations by locale for the ingredient
            final Map<String, IngredientTranslation> existingTranslationsByLocale = new HashMap<>();
            for (IngredientTranslation existingTranslation : ingredientTranslationDAO.listByIngredientId(ingredient.getId())) {
                existingTranslationsByLocale.put(existingTranslation.getLocale(), existingTranslation);
            }

            // Update existing translations and create new ones
            for (IngredientTranslation translation : ingredient.getTranslations()) {
                translation.setIngredientId(ingredient.getId());
                if (existingTranslationsByLocale.containsKey(translation.getLocale())) {
                    ingredientTranslationDAO.update(translation, conn);
                } else {
                    ingredientTranslationDAO.create(translation, conn);
                }
            }

            // Delete translations that are not in the provided ingredient ?¿?

            conn.commit();
            LOG.info("Ingredient updated successfully");

            return ingredient;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    //============     DELETE     ============

    /**
     * Deletes an ingredient from the database. The ingredient will be retrieved by the provided id and deleted if it exists.
     * The ingredient translations will be automatically deleted by the database through cascading.
     * 
     * @param ingredientId the id of the ingredient to delete.
     * @throws DAOException if an error happens while deleting the ingredient.
     * @throws IllegalArgumentException if no ingredient exists with the provided id, or if the id is invalid.
     */
    public void delete(long ingredientId)
    throws DAOException, IllegalArgumentException {
        ingredientDAO.delete(ingredientId); 
    }
    
}
