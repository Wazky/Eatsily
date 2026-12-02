export const ENDPOINTS = {
    AUTH: {
        LOGIN: '/auth/login',
        LOGOUT: '/auth/logout',
        REGISTER: '/auth/register',
        REFRESH: '/auth/refresh'
    },
    USERS: {
        BASE: '/users',
        BY_ID: (userId) => `/users/${userId}`,
        PROFILE: '/users/profile',
        ME: '/users/me',
        ME_PERSONAL: '/users/me/personal',
        ME_EMAIL: '/users/me/email',
        ME_PASSWORD: '/users/me/password',
        ME_PREFERENCES: '/users/me/preferences'
    },
    RECIPES: {
        BASE: '/recipes',
        MY_RECIPES: '/recipes/my',
        BY_ID: (recipeId) => `/recipes/${recipeId}`,
        VISIBILITY: (recipeId) => `/recipes/${recipeId}/visibility`,
        TRANSLATION: (recipeId, locale) => `/recipes/${recipeId}/translation/${locale}`,
        TRANSLATIONS: (recipeId) => `/recipes/${recipeId}/translations`,
        STEPS: (recipeId) => `/recipes/${recipeId}/steps`,
        STEP_BY_ID: (recipeId, stepId) => `/recipes/${recipeId}/steps/${stepId}`
    },
    CATALOG: {
        UNITS: '/catalog/units',
        INGREDIENTS: '/catalog/ingredients',
        CATEGORIES: '/catalog/categories',
        ALLERGENS: '/catalog/allergens'
    },
    LIBRARIES: {
        BASE: '/libraries',
        MY_LIBRARIES: '/libraries/my',
        BY_ID: (libraryId) => `/libraries/${libraryId}`,
        RECIPE: (libraryId, recipeId) => `/libraries/${libraryId}/recipes/${recipeId}`
    },
    IMAGES: {
        UPLOAD: '/images',
        BY_FILENAME: (filename) => `/images/${filename}`
    }
}