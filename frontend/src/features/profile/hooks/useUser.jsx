import { useState, useCallback, useEffect } from "react";
import UserService from "../services/UserService";
import { useAuthContext } from "../../auth/context/AuthContext";

function toAccountError(result, fallbackMessage) {
    const error = new Error(result.error?.message || fallbackMessage);
    error.code = result.error?.code ?? null;
    error.field = result.error?.details?.field ?? null;
    error.details = result.error?.details ?? {};
    return error;
}

export default function useUser() {

    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const { updateUserData } = useAuthContext();

    const loadProfile = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const userData = await UserService.getProfile();

            if (userData.success) {
                setUser(userData.data);
                return userData.data;
            } else{
                throw new Error(userData.error?.message || 'Failed to load user profile');
            }

        } catch (err) {
            setError(err.message);

        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadProfile();
    }, [loadProfile]);

    const updatePersonalData = useCallback(async (data) => {
        const result = await UserService.updatePersonalData(data);
        if (!result.success) {
            throw toAccountError(result, 'Failed to update personal data');
        }
        setUser(result.data);
        return result.data;
    }, []);

    const updateEmail = useCallback(async (data) => {
        const result = await UserService.updateEmail(data);
        if (!result.success) {
            throw toAccountError(result, 'Failed to update email');
        }
        setUser(result.data);
        updateUserData({ email: result.data.email });
        return result.data;
    }, [updateUserData]);

    const changePassword = useCallback(async (data) => {
        const result = await UserService.changePassword(data);
        if (!result.success) {
            throw toAccountError(result, 'Failed to change password');
        }
    }, []);

    const updatePreferences = useCallback(async (data) => {
        const result = await UserService.updatePreferences(data);
        if (!result.success) {
            throw toAccountError(result, 'Failed to update preferences');
        }
        setUser(result.data);
        updateUserData({ preferredLocale: result.data.preferredLocale });
        return result.data;
    }, [updateUserData]);

    const deleteAccount = useCallback(async (data) => {
        const result = await UserService.deleteAccount(data);
        if (!result.success) {
            throw toAccountError(result, 'Failed to delete account');
        }
    }, []);

    return {
        user,
        loading,
        error,
        loadProfile,
        updatePersonalData,
        updateEmail,
        changePassword,
        updatePreferences,
        deleteAccount
    };
}