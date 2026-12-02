import { required } from "../../../../utils/validation/validationHelpers";

const LOCALE_FIELD_NAME = 'entitites.recipe.labels.locale';

export const recipeLocaleValidationRules = [
    required(LOCALE_FIELD_NAME)
];