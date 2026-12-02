import $, { url } from '../../../services/api/ApiConfig';
import { ENDPOINTS } from '../../../services/api/endpoints';

class LibraryService {

    async listMyLibraries(recipeId = null) {
        try {
            const params = {};
            if (recipeId) params.recipeId = recipeId;

            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.MY_LIBRARIES),
                method: 'GET',
                data: params
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    async listUserLibraries(username) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.BASE),
                method: 'GET',
                data: { owner: username }
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                status: error.status,
                error: error.responseJSON
            };
        }
    }

    async getLibrary(libraryId, locale = null) {
        try {
            const params = {};
            if (locale) params.locale = locale;

            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.BY_ID(libraryId)),
                method: 'GET',
                data: params
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                status: error.status,
                error: error.responseJSON
            };
        }
    }

    async createLibrary(libraryData) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.BASE),
                method: 'POST',
                data: JSON.stringify(libraryData)
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    async updateLibrary(libraryId, libraryData) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.BY_ID(libraryId)),
                method: 'PUT',
                data: JSON.stringify(libraryData)
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    async deleteLibrary(libraryId) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.BY_ID(libraryId)),
                method: 'DELETE'
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    async addRecipe(libraryId, recipeId) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.RECIPE(libraryId, recipeId)),
                method: 'PUT'
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    async removeRecipe(libraryId, recipeId) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.LIBRARIES.RECIPE(libraryId, recipeId)),
                method: 'DELETE'
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

}

export default new LibraryService();