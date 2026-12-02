import { useCallback, useEffect, useState } from "react";
import CatalogService from "../services/CatalogService";

/**
 * Hook to fetch the whole ingredient catalog (no search pattern).
 * Only fetches while `enabled` is true, so callers can skip the request when they don't need it.
 *
 * @param {string|null} locale - Optional locale for translated ingredient names
 * @param {boolean} enabled - Whether the catalog should be fetched
 * @returns {Object} - { ingredients, loading, error }
 *   - ingredients: Array of ingredients ({id, translation, category, allergens})
 *   - loading: Boolean indicating if the fetch is in progress
 *   - error: Error message if the fetch failed, otherwise null
 */
export default function useIngredients(locale = null, enabled = true) {
    const [ingredients, setIngredients] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const fetchIngredients = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const result = await CatalogService.searchIngredients(null, locale);

            if (result.success) {
                setIngredients(result.data);
            } else {
                throw new Error(result.error?.message || "Failed to fetch ingredients");
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [locale]);

    useEffect(() => {
        if (enabled) fetchIngredients();
    }, [enabled, fetchIngredients]);

    return { ingredients, loading, error };

}