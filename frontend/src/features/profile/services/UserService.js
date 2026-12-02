import $, { url } from "../../../services/api/ApiConfig";
import { ENDPOINTS } from "../../../services/api/endpoints";
import tokenManager from "../../auth/services/tokenManager";

class UserService {

    /**
     * Get user profile
     */
    async getProfile() {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.USERS.PROFILE),
                method: 'GET'
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            }
        }
    }

    /**
     * Replace name and surname. Returns the updated profile.
     */
    async updatePersonalData({ name, surname }) {
        return this.send('PUT', ENDPOINTS.USERS.ME_PERSONAL, { name, surname });
    }

    /**
     * Replace the email (requires the current password). Returns the updated profile.
     */
    async updateEmail({ email, currentPassword }) {
        return this.send('PUT', ENDPOINTS.USERS.ME_EMAIL, { email, currentPassword });
    }

    /**
     * Replace the password. The backend closes the other sessions and returns
     * a new token pair for this one, which is stored right away.
     */
    async changePassword({ currentPassword, newPassword }) {
        const result = await this.send('PUT', ENDPOINTS.USERS.ME_PASSWORD, { currentPassword, newPassword });

        if (result.success) {
            tokenManager.setAccessToken(result.data.accessToken);
            tokenManager.setRefreshToken(result.data.refreshToken);
        }

        return result;
    }

    /**
     * Save the preferred locale in the account (null removes it). Returns the updated profile.
     */
    async updatePreferences({ locale }) {
        return this.send('PUT', ENDPOINTS.USERS.ME_PREFERENCES, { locale });
    }

    /**
     * Delete the account (requires the current password). The session is not
     * cleared here: the caller has to log out.
     */
    async deleteAccount({ currentPassword }) {
        return this.send('DELETE', ENDPOINTS.USERS.ME, { currentPassword }, { dataType: 'text' });
    }

    async send(method, endpoint, body, options = {}) {
        try {
            const response = await $.ajax({
                url: url(endpoint),
                method,
                data: JSON.stringify(body),
                ...options
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                status: error.status,
                error: error.responseJSON ?? parseJson(error.responseText)
            };
        }
    }
}

function parseJson(text) {
    try {
        return JSON.parse(text);
    } catch {
        return undefined;
    }
}

export default new UserService();