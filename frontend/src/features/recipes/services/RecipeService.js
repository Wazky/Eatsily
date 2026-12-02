import $, { url } from '../../../services/api/ApiConfig';
import { ENDPOINTS } from '../../../services/api/endpoints';
import { toRecipeQuery } from '../utils/recipeFilters';

class RecipeService {

    async getRecipe(recipeId, locale = null) {
        try {
            const params = {};
            if (locale) params.locale = locale;
            
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.BY_ID(recipeId)),
                method: 'GET',
                data: params                
            });

            return {
                success: true,
                data: response
            };
        

        } catch (error) {
            console.error('FAXXXXXOOOOOOO', error);
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    async listRecipes(filters = {}) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.BASE),
                method: 'GET',
                data: toRecipeQuery(filters),
                // Send arrays as repeated params (ingredient=3&ingredient=8); Jersey does not understand ingredient[]=3
                traditional: true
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

    async listMyRecipes(locale = null) {
        try {
            const params = {};
            if (locale) params.locale = locale;

            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.MY_RECIPES),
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

    async createRecipe(recipeData) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.BASE),
                method: 'POST',
                data: JSON.stringify(recipeData)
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

    async updateVisibility(recipeId, newVisibility) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.VISIBILITY(recipeId)),
                method: 'PUT',
                data: JSON.stringify({ public: newVisibility }),
                dataType: 'text' ,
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

    async updateRecipe(recipeId, recipeData) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.BY_ID(recipeId)),
                method: 'PUT',
                data: JSON.stringify(recipeData)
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

    async addRecipeTranslation(recipeId, payload) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.TRANSLATIONS(recipeId)),
                method: 'POST',
                data: JSON.stringify(payload)
            });

            return {
                success: true,
                data: response
            }
            
        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            }
        }
    }

    async updateRecipeTranslation(recipeId, locale, payload) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.TRANSLATION(recipeId, locale)),
                method: 'PUT',
                data: JSON.stringify(payload)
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

    async addRecipeStep(recipeId, stepPayload) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.STEPS(recipeId)),
                method: 'POST',
                data: JSON.stringify(stepPayload)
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

    async updateRecipeStep(recipeId, stepId, payload) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.STEP_BY_ID(recipeId, stepId)),
                method: 'PUT',
                data: JSON.stringify(payload)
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

    async deleteRecipeStep(recipeId, stepId, locale = null) {
        try {
            const params = {};
            if (locale) params.locale = locale;

            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.STEP_BY_ID(recipeId, stepId)),
                method: 'DELETE',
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

    async deleteRecipe(recipeId) {
        try {
            const response = await $.ajax({
                url: url(ENDPOINTS.RECIPES.BY_ID(recipeId)),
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

export default new RecipeService();