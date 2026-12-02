import { useCallback, useEffect, useState } from "react";
import RecipeService from "../services/RecipeService";

/**
 * Loads the public recipes matching the given search filters.
 * Reloads whenever the filters object changes, so the caller must memoize it.
 *
 * @param {Object} filters - Filters object (see utils/recipeFilters.js).
 */
export default function useRecipes(filters) {
    const[recipes, setRecipes] = useState([]);
    const[loading, setLoading] = useState(false);
    const[error, setError] = useState(null);

    const fetchRecipes = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const result = await RecipeService.listRecipes(filters);

            if (result.success) {
                setRecipes(result.data);
                return result.data;
            } else {
                throw new Error(result.error?.message || 'Failed to load recipes');
            }
        } catch (error) {
            setError(error.message);
            throw error;
        } finally {
            setLoading(false);
        }
    }, [filters]);

    useEffect(() => {
        fetchRecipes();
    }, [fetchRecipes]);

    return {
        recipes,
        loading,
        error,
        fetchRecipes
    };
}