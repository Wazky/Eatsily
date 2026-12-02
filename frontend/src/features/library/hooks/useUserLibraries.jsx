import { useState, useCallback, useEffect } from "react";
import LibraryService from "../services/LibraryService";

export default function useUserLibraries(username) {
    const [libraries, setLibraries] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [notFound, setNotFound] = useState(false);

    const fetchUserLibraries = useCallback(async () => {
        setLoading(true);
        setError(null);
        setNotFound(false);

        try {
            const result = await LibraryService.listUserLibraries(username);

            if (result.success) {
                setLibraries(result.data);
            } else if (result.status === 404) {
                setNotFound(true);
            } else {
                throw new Error(result.error?.message || 'Failed to load user libraries');
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [username]);

    useEffect(() => {
        fetchUserLibraries();
    }, [fetchUserLibraries]);

    return {
        libraries,
        loading,
        error,
        notFound,
        fetchUserLibraries
    };
}