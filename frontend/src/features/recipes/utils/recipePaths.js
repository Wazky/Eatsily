import { ROUTES } from "../../../constants/routes";
import { SUPPORTED_LOCALES } from "../constants";

/**
 * Builds the recipe detail path, optionally opening it in a given locale (?locale=).
 *
 * @param {number|string} id - Recipe id.
 * @param {string} [locale] - Locale to open the detail in; omitted if empty.
 * @returns {string} The detail path.
 */
export function recipeDetailPath(id, locale) {
    const path = ROUTES.RECIPE_DETAIL.replace(':id', id);
    return locale ? `${path}?locale=${locale}` : path;
}

/**
 * Returns the locale if it is one of the supported ones, otherwise the fallback.
 *
 * @param {string|null} locale - Locale to check (e.g. from the URL).
 * @param {string} fallback - Locale to use when it is missing or not supported.
 * @returns {string} A supported locale.
 */
export function supportedLocaleOr(locale, fallback) {
    return SUPPORTED_LOCALES.some(l => l.value === locale) ? locale : fallback;
}