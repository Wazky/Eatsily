import $, { url } from '../../../services/api/ApiConfig';
import { ENDPOINTS } from '../../../services/api/endpoints';

class CatalogService {

    async listUnits(type = null, locale = null) {
        try {
            const params = {};

            if (type) {
                params.type = type;
            }

            if (locale) {
                params.locale = locale;
            }

            const response = await $.ajax({
                url: url(ENDPOINTS.CATALOG.UNITS),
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
            }
        }
    }


    async searchIngredients(search = null, locale = null) {
        try {
            const params = {};

            if (search) {
                params.pattern = search;
            }

            if (locale) {
                params.locale = locale;
            }

            const response = await $.ajax({
                url: url(ENDPOINTS.CATALOG.INGREDIENTS),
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

    async listAllergens(locale = null) {
        try {
            const params = {};
            if (locale) params.locale = locale;

            const response = await $.ajax({
                url: url(ENDPOINTS.CATALOG.ALLERGENS),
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

    async listCategories() {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.CATALOG.CATEGORIES),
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
            };
        }
    }

}

export default new CatalogService();