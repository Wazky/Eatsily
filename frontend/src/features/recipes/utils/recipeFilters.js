/**
 * Recipe search filters <-> query string.
 *
 * The browser URL (/recipes?...) and the API (GET /recipes?...) use the same
 * parameter names, so both directions are handled here:
 *   - parseRecipeFilters: URL search params -> filters object (used by the list page).
 *   - toRecipeQuery: filters object -> query params (used by RecipeService and to update the URL).
 *
 * Repeated parameters (ingredient, excludeAllergen, difficulty) are sent repeated
 * (ingredient=3&ingredient=8), never as ingredient[]=3.
 */

const PARAMS = {
    LOCALE: 'locale',
    TITLE: 'title',
    INGREDIENT: 'ingredient',
    EXCLUDE_ALLERGEN: 'excludeAllergen',
    MAX_TIME: 'maxTime',
    DIFFICULTY: 'difficulty',
    LUNCHBOX: 'lunchbox'
};

/**
 * Builds the filters object from the URL search params.
 * Invalid values (non-numeric ids, maxTime <= 0) are ignored instead of sent to the API.
 *
 * @param {URLSearchParams} searchParams - Search params of the current URL.
 * @param {string} defaultLocale - Locale used when the URL has none (the app language).
 * @returns {Object} Filters object.
 */
export function parseRecipeFilters(searchParams, defaultLocale) {
    const maxTime = Number.parseInt(searchParams.get(PARAMS.MAX_TIME), 10);

    return {
        locale: searchParams.get(PARAMS.LOCALE) || defaultLocale,
        title: (searchParams.get(PARAMS.TITLE) || '').trim(),
        ingredients: searchParams.getAll(PARAMS.INGREDIENT)
            .map(id => Number.parseInt(id, 10))
            .filter(id => Number.isInteger(id) && id > 0),
        excludedAllergens: searchParams.getAll(PARAMS.EXCLUDE_ALLERGEN).filter(Boolean),
        maxTime: maxTime > 0 ? maxTime : null,
        difficulties: searchParams.getAll(PARAMS.DIFFICULTY).filter(Boolean),
        lunchbox: searchParams.get(PARAMS.LUNCHBOX) === 'true'
    };
}

/**
 * Converts a filters object into query params, leaving out empty filters.
 * Arrays are kept as arrays: jQuery ($.ajax with traditional: true) and
 * react-router (setSearchParams) both send them as repeated parameters.
 *
 * @param {Object} filters - Filters object (see parseRecipeFilters).
 * @returns {Object} Plain object with the API parameter names.
 */
export function toRecipeQuery(filters) {
    const query = {};

    if (filters.locale) query[PARAMS.LOCALE] = filters.locale;
    if (filters.title) query[PARAMS.TITLE] = filters.title;
    if (filters.ingredients?.length) query[PARAMS.INGREDIENT] = filters.ingredients.map(String);
    if (filters.excludedAllergens?.length) query[PARAMS.EXCLUDE_ALLERGEN] = filters.excludedAllergens;
    if (filters.maxTime) query[PARAMS.MAX_TIME] = String(filters.maxTime);
    if (filters.difficulties?.length) query[PARAMS.DIFFICULTY] = filters.difficulties;
    if (filters.lunchbox) query[PARAMS.LUNCHBOX] = 'true';

    return query;
}

/**
 * @param {Object} filters - Filters object (see parseRecipeFilters).
 * @returns {number} Number of active filters, not counting locale.
 */
export function countActiveFilters(filters) {
    return (filters.title ? 1 : 0) + countPanelFilters(filters);
}

/**
 * @param {Object} filters - Filters object (see parseRecipeFilters).
 * @returns {number} Number of active filters of the filters panel (no title, no locale).
 */
export function countPanelFilters(filters) {
    return filters.ingredients.length
        + filters.excludedAllergens.length
        + (filters.maxTime ? 1 : 0)
        + filters.difficulties.length
        + (filters.lunchbox ? 1 : 0);
}