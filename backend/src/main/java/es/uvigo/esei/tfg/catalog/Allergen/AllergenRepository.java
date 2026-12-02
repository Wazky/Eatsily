package es.uvigo.esei.tfg.catalog.Allergen;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.uvigo.esei.tfg.common.exceptions.DAOException;
import es.uvigo.esei.tfg.common.persistence.BaseRepository;

/**
 * Repository for {@link Allergen} domain objects. Allergens are seeded directly via SQL,
 * so this repository is read-only.
 */
public class AllergenRepository extends BaseRepository {
    private static final Logger LOG = Logger.getLogger(AllergenRepository.class.getName());

    private final AllergenDAO allergenDAO;
    private final AllergenTranslationDAO allergenTranslationDAO;

    public AllergenRepository() {
        this(new AllergenDAO(), new AllergenTranslationDAO());
    }

    public AllergenRepository(AllergenDAO allergenDAO, AllergenTranslationDAO allergenTranslationDAO) {
        this.allergenDAO = requireNonNull(allergenDAO, "AllergenDAO cannot be null");
        this.allergenTranslationDAO = requireNonNull(allergenTranslationDAO, "AllergenTranslationDAO cannot be null");
    }

    //============     READ     ============

    /**
     * Finds all the allergens, including all their translations.
     *
     * @return a list with all the allergens and their translations.
     * @throws DAOException if an error occurs while fetching the allergens.
     */
    public List<Allergen> findAll()
    throws DAOException {
        return findAll(null);
    }

    /**
     * Finds all the allergens, optionally filtering translations by locale.
     *
     * @param locale the locale of the translations to include. If {@code null}, all translations are included.
     * @return a list with all the allergens and their translations matching the provided locale filter.
     * @throws DAOException if an error occurs while fetching the allergens.
     */
    public List<Allergen> findAll(String locale)
    throws DAOException {
        final List<Allergen> allergens = allergenDAO.list();
        if (allergens.isEmpty()) return allergens;

        attachTranslations(allergens, locale);
        return allergens;
    }

    /**
     * Batch-retrieves a set of allergens by id, with their translations attached.
     * Designed for callers that already know which ids they need (e.g. another repository
     * resolving foreign keys, such as {@code IngredientRepository} hydrating an ingredient's
     * allergens) and want to avoid N+1 queries.
     *
     * <p>Issues two queries total regardless of the input size: one to fetch the allergens
     * and one to fetch their translations.</p>
     *
     * <p>The returned map preserves the iteration order of the input ids and contains an
     * entry only for the ids that actually exist in the database.</p>
     *
     * @param ids the ids to load. If {@code null} or empty, returns an empty map.
     * @param locale optional locale to filter the attached translations. If {@code null}, all
     *               translations are attached.
     * @return a map keyed by allergen id with the hydrated allergen as value.
     * @throws DAOException if an error happens while loading the allergens.
     */
    public Map<Long, Allergen> findByIds(Collection<Long> ids, String locale)
    throws DAOException {
        if (ids == null || ids.isEmpty()) return new LinkedHashMap<>();

        final Set<Long> uniqueIds = new HashSet<>(ids); // Remove possible duplicates

        final List<Allergen> allergens = allergenDAO.getByIds(uniqueIds);
        if (allergens.isEmpty()) return new LinkedHashMap<>();

        final Map<Long, Allergen> byId = new LinkedHashMap<>();
        for (Long id : ids) {
            for (Allergen allergen : allergens) {
                if (allergen.getId() == id && !byId.containsKey(id)) {
                    allergen.setTranslations(new ArrayList<>());
                    byId.put(id, allergen);
                }
            }
        }

        final List<AllergenTranslation> translations = allergenTranslationDAO.getByAllergenIds(uniqueIds, locale);
        for (AllergenTranslation translation : translations) {
            final Allergen allergen = byId.get(translation.getAllergenId());
            if (allergen != null) {
                allergen.getTranslations().add(translation);
            }
        }

        return byId;
    }

    /**
     * Batch-resolves the allergens linked to each of the provided ingredients, with their
     * translations attached. Designed for {@code IngredientRepository} to hydrate an
     * ingredient's allergens without an N+1 query per ingredient.
     *
     * @param ingredientIds the ids of the ingredients to resolve allergens for. If {@code null} or empty, returns an empty map.
     * @param locale optional locale to filter the attached translations. If {@code null}, all translations are attached.
     * @return a map keyed by ingredient id, with the hydrated list of allergens linked to that ingredient as value.
     *         Ingredients with no linked allergens are absent from the map.
     * @throws DAOException if an error happens while resolving the allergens.
     */
    public Map<Long, List<Allergen>> findByIngredientIds(Collection<Long> ingredientIds, String locale)
    throws DAOException {
        if (ingredientIds == null || ingredientIds.isEmpty()) return new LinkedHashMap<>();

        final Map<Long, Set<Long>> allergenIdsByIngredientId = allergenDAO.getAllergenIdsByIngredientIds(ingredientIds);
        if (allergenIdsByIngredientId.isEmpty()) return new LinkedHashMap<>();

        final Set<Long> allAllergenIds = new HashSet<>();
        for (Set<Long> allergenIds : allergenIdsByIngredientId.values()) {
            allAllergenIds.addAll(allergenIds);
        }

        final Map<Long, Allergen> allergensById = findByIds(allAllergenIds, locale);

        final Map<Long, List<Allergen>> result = new LinkedHashMap<>();
        for (Map.Entry<Long, Set<Long>> entry : allergenIdsByIngredientId.entrySet()) {
            final List<Allergen> allergens = new ArrayList<>();
            for (Long allergenId : entry.getValue()) {
                final Allergen allergen = allergensById.get(allergenId);
                if (allergen != null) {
                    allergens.add(allergen);
                }
            }
            result.put(entry.getKey(), allergens);
        }

        return result;
    }

    //============     INTERNAL HELPERS     ============

    private void attachTranslations(List<Allergen> allergens, String locale)
    throws DAOException {
        for (Allergen allergen : allergens) {
            final List<AllergenTranslation> translations = new ArrayList<>();
            if (locale == null) {
                translations.addAll(allergenTranslationDAO.getByAllergenId(allergen.getId()));
            } else {
                try {
                    translations.add(allergenTranslationDAO.getByIdAndLocale(allergen.getId(), locale));
                } catch (IllegalArgumentException | DAOException e) {
                    LOG.log(Level.WARNING, "No translation found for allergen " + allergen.getId() + " and locale " + locale, e);
                }
            }
            allergen.setTranslations(translations);
        }
    }

}