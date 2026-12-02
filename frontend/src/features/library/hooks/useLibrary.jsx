import { useState, useCallback, useEffect } from "react";
import { useTranslation } from "react-i18next";
import LibraryService from "../services/LibraryService";
import { toLibraryRequest } from "../utils/libraryRequest";

export default function useLibrary(libraryId) {
    const { i18n } = useTranslation();
    const locale = i18n.language;

    const [library, setLibrary] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [notFound, setNotFound] = useState(false);

    const fetchLibrary = useCallback(async () => {
        setLoading(true);
        setError(null);
        setNotFound(false);

        try {
            const result = await LibraryService.getLibrary(libraryId, locale);

            if (result.success) {
                setLibrary(result.data);
            } else if (result.status === 404) {
                setNotFound(true);
            } else {
                throw new Error(result.error?.message || 'Failed to load library');
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [libraryId, locale]);

    useEffect(() => {
        fetchLibrary();
    }, [fetchLibrary]);

    const updateLibrary = useCallback(async (libraryData) => {
        const result = await LibraryService.updateLibrary(libraryId, libraryData);

        if (!result.success) {
            throw new Error(result.error?.message || 'Failed to update library');
        }

        setLibrary(prev => ({ ...prev, ...result.data }));
        return result.data;
    }, [libraryId]);

    const toggleLibraryVisibility = useCallback(async () => {
        setError(null);
        const result = await LibraryService.updateLibrary(
            libraryId,
            { ...toLibraryRequest(library), public: !library.public }
        );

        if (result.success) {
            setLibrary(prev => ({ ...prev, ...result.data }));
        } else {
            setError(result.error?.message || 'Failed to update library visibility');
        }
    }, [libraryId, library]);

    const deleteLibrary = useCallback(async () => {
        setError(null);
        const result = await LibraryService.deleteLibrary(libraryId);

        if (!result.success) {
            setError(result.error?.message || 'Failed to delete library');
        }

        return result.success;
    }, [libraryId]);

    const removeRecipe = useCallback(async (recipeId) => {
        setError(null);
        const result = await LibraryService.removeRecipe(libraryId, recipeId);

        if (result.success) {
            setLibrary(prev => ({
                ...prev,
                recipeCount: result.data.recipeCount,
                recipes: prev.recipes.filter(r => r.id !== recipeId)
            }));
        } else {
            setError(result.error?.message || 'Failed to remove recipe from library');
        }
    }, [libraryId]);

    return {
        library,
        loading,
        error,
        notFound,
        fetchLibrary,
        updateLibrary,
        toggleLibraryVisibility,
        deleteLibrary,
        removeRecipe
    };
}