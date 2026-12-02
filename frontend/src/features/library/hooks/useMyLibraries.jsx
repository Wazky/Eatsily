import { useState, useCallback, useEffect } from "react";
import LibraryService from "../services/LibraryService";
import { toLibraryRequest } from "../utils/libraryRequest";

export default function useMyLibraries(recipeId = null) {
    const [libraries, setLibraries] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    const fetchMyLibraries = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const result = await LibraryService.listMyLibraries(recipeId);

            if (result.success) {
                setLibraries(result.data);
            } else {
                throw new Error(result.error?.message || 'Failed to load your libraries');
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [recipeId]);

    useEffect(() => {
        fetchMyLibraries();
    }, [fetchMyLibraries]);

    const createLibrary = useCallback(async (libraryData) => {
        const result = await LibraryService.createLibrary(libraryData);

        if (!result.success) {
            throw new Error(result.error?.message || 'Failed to create library');
        }

        setLibraries(prev => [result.data, ...prev]);
        return result.data;
    }, []);

    const updateLibrary = useCallback(async (libraryId, libraryData) => {
        const result = await LibraryService.updateLibrary(libraryId, libraryData);

        if (!result.success) {
            throw new Error(result.error?.message || 'Failed to update library');
        }

        setLibraries(prev => prev.map(l => l.id === libraryId ? result.data : l));
        return result.data;
    }, []);

    const deleteLibrary = useCallback(async (libraryId) => {
        setError(null);
        const result = await LibraryService.deleteLibrary(libraryId);

        if (result.success) {
            setLibraries(prev => prev.filter(l => l.id !== libraryId));
        } else {
            setError(result.error?.message || 'Failed to delete library');
        }
    }, []);

    const toggleLibraryVisibility = useCallback(async (library) => {
        setError(null);
        const result = await LibraryService.updateLibrary(
            library.id,
            { ...toLibraryRequest(library), public: !library.public }
        );

        if (result.success) {
            setLibraries(prev => prev.map(l => l.id === library.id ? result.data : l));
        } else {
            setError(result.error?.message || 'Failed to update library visibility');
        }
    }, []);

    const toggleRecipe = useCallback(async (library) => {
        const result = library.containsRecipe
            ? await LibraryService.removeRecipe(library.id, recipeId)
            : await LibraryService.addRecipe(library.id, recipeId);

        if (!result.success) {
            throw new Error(result.error?.message || 'Failed to update library recipes');
        }

        setLibraries(prev => prev.map(l =>
            l.id === library.id ? { ...result.data, containsRecipe: !library.containsRecipe } : l
        ));
    }, [recipeId]);

    return {
        libraries,
        loading,
        error,
        fetchMyLibraries,
        createLibrary,
        updateLibrary,
        deleteLibrary,
        toggleLibraryVisibility,
        toggleRecipe
    };
}