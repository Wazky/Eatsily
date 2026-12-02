package es.uvigo.esei.tfg.catalog.IngredientCategory;

import es.uvigo.esei.tfg.catalog.Ingredient.Ingredient;

import static java.util.Objects.requireNonNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import java.util.logging.Level; 

import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryDAO;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryTranslationDAO;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategory;
import es.uvigo.esei.tfg.catalog.IngredientCategory.IngredientCategoryTranslation;
import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;

public class IngredientCategoryRepository extends BaseRepository {
    private static final Logger LOG = Logger.getLogger(IngredientCategoryRepository.class.getName());

    private final IngredientCategoryDAO ingredientCategoryDAO;
    private final IngredientCategoryTranslationDAO ingredientCategoryTranslationDAO;

    public IngredientCategoryRepository() {
        this(new IngredientCategoryDAO(), new IngredientCategoryTranslationDAO());
    }

    public IngredientCategoryRepository(IngredientCategoryDAO ingredientCategoryDAO, IngredientCategoryTranslationDAO ingredientCategoryTranslationDAO) {
        this.ingredientCategoryDAO = requireNonNull(ingredientCategoryDAO, "IngredientCategoryDAO cannot be null");
        this.ingredientCategoryTranslationDAO = requireNonNull(ingredientCategoryTranslationDAO, "IngredientCategoryTranslationDAO cannot be null");
    }

    //============     READ     ============

    /**
     * Finds an ingredient category by its id, including all its translations.
     */    
    public IngredientCategory findById(long id)
    throws DAOException, IllegalArgumentException {
        return findById(id, null);
    }

    /**
     * Finds an ingredient category by its id, optionally filtering its translations by locale.
     *
     * @param id the id of the category to find.
     * @param locale the locale of the translation to include. If {@code null}, all translations are included.
     * @return the category with the provided id and the requested translations.
     * @throws DAOException if an error happens while fetching the category.
     * @throws IllegalArgumentException if no category exists with the provided id.
     */    
    public IngredientCategory findById(long id, String locale)
    throws DAOException, IllegalArgumentException {
        final IngredientCategory category = ingredientCategoryDAO.get(id);
        
        final List<IngredientCategoryTranslation> translations = new ArrayList<>();
        if (locale == null) {
            translations.addAll(ingredientCategoryTranslationDAO.getByCategoryId(id));
        } else {
            try {
                translations.add(ingredientCategoryTranslationDAO.getByIdAndLocale(id, locale));
            } catch (IllegalArgumentException e) {
                LOG.warning("No translation found for ingredient category " + id + " and locale " + locale);
            }
        }

        category.setTranslations(translations);
        return category;
    }

    /**
     * Finds all the ingredient categories, including all their translations.
     * 
     * @return a list with all the ingredient categories and their translations.
     */
    public List<IngredientCategory> findAll()
    throws DAOException {
        return findAll(null);
    }

    /**
     * Finds all the ingredient categories, optionally filtering translations by locale.
     * 
     * @param locale the locale of the translations to include. If {@code null}, all translations are included.
      * @return a list with all the ingredient categories and their translations matching the provided locale filter.
     */    
    public List<IngredientCategory> findAll(String locale)
    throws DAOException {
        final List<IngredientCategory> categories = ingredientCategoryDAO.list();
        if (categories.isEmpty()) return categories;

        attachTranslations(categories, locale);
        return categories;
    }

    /**
     * Batch-retrieves a set of categories by id, with their translations attached.
     * Designed for callers that already know which ids they need (e.g. another repository
     * resolving foreign keys) and want to avoid N+1 queries.
     *
     * <p>Issues two queries total regardless of the input size: one to fetch the categories
     * and one to fetch their translations.</p>
     *
     * <p>The returned map preserves the iteration order of the input ids and contains an
     * entry only for the ids that actually exist in the database.</p>
     *
     * @param ids the ids to load. If {@code null} or empty, returns an empty map.
     * @param locale optional locale to filter the attached translations. If {@code null}, all
     *               translations are attached.
     * @return a map keyed by category id with the hydrated category as value.
     * @throws DAOException if an error happens while loading the categories.
     */
    public Map<Long, IngredientCategory> findByIds(Collection<Long> ids, String locale)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedHashMap<>();

        final Set<Long> uniqueIds = new HashSet<>(ids); // Remove possible duplicates 

        final List<IngredientCategory> categories = ingredientCategoryDAO.getByIds(uniqueIds);
        if (categories.isEmpty()) return new LinkedHashMap<>();

        final Map<Long, IngredientCategory> byId = new LinkedHashMap<>();
        for (Long id : ids) {
            for (IngredientCategory c : categories) {
                if(c.getId() == id && !byId.containsKey(id)) {
                    c.setTranslations(new ArrayList<>());
                    byId.put(id, c);
                }
            }
        }

        final List<IngredientCategoryTranslation> trnaslations = ingredientCategoryTranslationDAO.getByCategoryIds(uniqueIds, locale);
        for ( IngredientCategoryTranslation t : trnaslations) {
            final IngredientCategory c = byId.get(t.getId());
            if (c != null) {
                c.getTranslations().add(t);
            }
        }
        return byId;
    }

    //============     WRITE     ============

    /**
     * Saves a new ingredient category with its translations in a single transaction.
     * The id generated for the category is propagated to all translations before they are persisted.
     *
     * @param category the category to save. Must not be {@code null}.
     * @return the persisted category with the generated id and the same translation list.
     * @throws DAOException if an error happens while saving the category.
     * @throws IllegalArgumentException if any field is invalid.
     */    
    public IngredientCategory save(IngredientCategory category) 
    throws DAOException, IllegalArgumentException {
        requireNonNull(category, "IngredientCategory cannot be null");

        Connection conn = null;
        try {
            conn = ingredientCategoryDAO.getConnection(null);
            conn.setAutoCommit(false);

            final IngredientCategory persistedCategory = ingredientCategoryDAO.create(category, null);

            if (category.getTranslations() != null) {
                for(IngredientCategoryTranslation translation : category.getTranslations()) {
                    translation.setId(persistedCategory.getId());
                    ingredientCategoryTranslationDAO.create(translation, conn);
                }
            }

            conn.commit();
            LOG.info("Ingredient category created with id " + persistedCategory.getId());
            return persistedCategory;

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error saving ingredient category", e);
            throw new DAOException("Error saving ingredient category", e);
        } finally {
            closeConnection(conn);
        }
    }

    /**
     * Updates an existing ingredient category's translations in a single transaction.
     *
     * <p>The {@link IngredientCategory} entity itself has no scalar fields beyond its id,
     * so this method only reconciles the translations: each translation is created if it
     * doesn't exist for that locale, or updated if it does. Translations that exist in the
     * database but are not present in {@code category} are <strong>not</strong> deleted.</p>
     *
     * @param category the category to update. Must have a valid id.
     * @return the updated category.
     * @throws DAOException if an error happens while updating.
     * @throws IllegalArgumentException if any field is invalid or no category exists with that id.
     */    
    public IngredientCategory update(IngredientCategory category)
    throws DAOException, IllegalArgumentException {
        requireNonNull(category, "IngredientCategory cannot be null");

        Connection conn = null; 
        try {
            conn = ingredientCategoryDAO.getConnection(null);
            conn.setAutoCommit(false);

            final Map<String, IngredientCategoryTranslation> existingByLocale = new HashMap<>();
            for (IngredientCategoryTranslation existing : ingredientCategoryTranslationDAO.getByCategoryId(category.getId())) {
                existingByLocale.put(existing.getLocale(), existing);
            }

            if (category.getTranslations() != null) {
                for (IngredientCategoryTranslation translation : category.getTranslations()) {
                    translation.setId(category.getId());
                    if (existingByLocale.containsKey(translation.getLocale())) {
                        ingredientCategoryTranslationDAO.update(translation, conn);
                    } else {
                        ingredientCategoryTranslationDAO.create(translation, conn);
                    }
                }
            }

            conn.commit();
            LOG.info("Ingredient cateogry updated successfully");
            return category;

        } catch (SQLException | DAOException e) {
            rollback(conn, e);
            throw new DAOException(e);
        } finally {
            closeConnection(conn);
        }
    }

    //============     DELETE     ============    

    /**
     * Deletes an ingredient category. Its translations are deleted automatically by the
     * database via the ON DELETE CASCADE foreign key on {@code ingredient_category_translations}.
     */
    private void delete(long categoryId)
    throws DAOException, IllegalArgumentException {
        ingredientCategoryDAO.delete(categoryId);
    }

    //============     INTERNAL HELPERS     ============


    private void attachTranslations(List<IngredientCategory> categories, String locale)
    throws DAOException {
        for (IngredientCategory category : categories) {
            final List<IngredientCategoryTranslation> translations = new ArrayList<>();
            if (locale == null) {
                translations.addAll(ingredientCategoryTranslationDAO.getByCategoryId(category.getId()));
            } else {
                try {
                    translations.add(ingredientCategoryTranslationDAO.getByIdAndLocale(category.getId(), locale));
                } catch (DAOException e) {
                    LOG.log(Level.SEVERE, "Error fetching translation for category " + category.getId() + " and locale " + locale, e);
                }
            }
            category.setTranslations(translations);
        }
    }


}
