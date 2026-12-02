import { useCallback, useEffect, useState } from "react";
import CatalogService from "../services/CatalogService";

/**
 * Hook to fetch the list of allergens from the catalog service.
 *
 * @param {string|null} locale - Optional locale for translated allergen names
 * @returns {Object} - { allergens, loading, error }
 *   - allergens: Array of allergens ({id, code, translations})
 *   - loading: Boolean indicating if the fetch is in progress
 *   - error: Error message if the fetch failed, otherwise null
 */
export default function useAllergens(locale = null) {
    const [allergens, setAllergens] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const fetchAllergens = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const result = await CatalogService.listAllergens(locale);

            if (result.success) {
                setAllergens(result.data);
            } else {
                throw new Error(result.error?.message || "Failed to fetch allergens");
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [locale]);

    useEffect(() => {
        fetchAllergens();
    }, [fetchAllergens]);

    return { allergens, loading, error };

}