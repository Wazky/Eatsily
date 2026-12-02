import { useCallback, useEffect, useState } from "react";
import RecipeService from "../services/RecipeService";
import { useTranslation } from "react-i18next";
import { useParams, useSearchParams } from "react-router-dom";
import { supportedLocaleOr } from "../utils/recipePaths";

export default function useRecipeDetail() {
    const { id } = useParams();
    const { i18n } = useTranslation();
    const [searchParams] = useSearchParams();

    const [recipe, setRecipe] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [locale, setLocale] = useState(supportedLocaleOr(searchParams.get('locale'), i18n.language));

    const fetchRecipe = useCallback(async (recipeId, requestedLocale) => {
        if (!recipeId) {
            const errorMsg = 'Recipe ID is required to fetch recipe details';
            setError(errorMsg);            
            throw new Error(errorMsg);
        }

        setLoading(true);
        setError(null);

        try {
            const result = await RecipeService.getRecipe(recipeId, requestedLocale);

            if (result.success) {
                setRecipe(result.data);
                const resolvedLocale = result.data.translation?.locale;
                if (resolvedLocale && resolvedLocale !== requestedLocale) {
                    setLocale(resolvedLocale);
                }
                return result.data;
            } else {
                throw new Error(result.error?.message || 'Failed to load recipe');
            }
        } catch (error) {
            setError(error.message);
            return false;
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        if (id) {
            fetchRecipe(id, locale)
        }
    }, [id, locale, fetchRecipe]);

    const changeLocale = (newLocale) => {
        setLocale(newLocale);
    }

    const toggleRecipeVisibility = useCallback(async (recipeId, newVisibility) => {
        try {
            const result = await RecipeService.updateVisibility(recipeId, newVisibility);

            if (result.success) {
                setRecipe(prev => ({ ...prev, public: newVisibility }));
                return true;
            } else {
                throw new Error(result.error?.message || 'Failed to update recipe visibility');
            }
        } catch (err) {
            setError(err.message);
            throw err;
        }
    }, []);

    const deleteRecipe = useCallback(async (recipeId) => {
        try {
            const result = await RecipeService.deleteRecipe(recipeId);

            if (result.success) {
                setRecipe(null);
                return true;
            } else {
                throw new Error(result.error?.message || 'Failed to delete recipe');
            }
        } catch (err) {
            setError(err.message);
            throw err;
        }
    }, []);

    return {
        recipe,
        loading,
        error,
        locale,
        fetchRecipe,
        changeLocale,
        toggleRecipeVisibility,
        deleteRecipe
    };

}