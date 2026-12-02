
import { useNavigate } from "react-router-dom";
import {
    recipeCreationStep1ValidationSchema,
    recipeCreationStep2ValidationSchema,
    recipeCreationStep3ValidationSchema,
    recipeCreationStep4ValidationSchema,
    recipeFullValidationSchema
} from "../validation/recipeCreationValidationSchema";
import { useMemo, useState } from "react";
import RecipeService from "../services/RecipeService";
import { ROUTES } from "../../../constants/routes";
import validators from "../../../utils/validation/validators";

const TOTAL_STEPS = 4;

// Step 4 has no specific fields, but we keep the structure for consistency
const FORM_STEP_SCHEMAS = {
    1: recipeCreationStep1ValidationSchema,
    2: recipeCreationStep2ValidationSchema,
    3: recipeCreationStep3ValidationSchema,
    4: recipeCreationStep4ValidationSchema 
};

const emptyIngredientDraft = {
    ingredientId: null,
    ingredientName: '',
    quantity: '',
    unitId: null,
    notes: ''
};

const emptyStepDraft = {
    id: null,
    stepNumber: null,
    title: '',
    description: '',
    durationMinutes: 0,
    type: 'PREPARATION',
    imagePath: null
};

const initialFormData = {
    // Step 0: Locale
    locale: localStorage.getItem('language') || 'en',
    // Step 1: Basic Info
    title : '',
    description: '',
    difficulty: 'none',
    servings: 1,
    imagePath: null,
    // Step 2: Ingredients
    ingredients: [],
    // Step 3: Preparation Steps
    steps: [],
    // Step 4: Publish Options
    isPublic: false,
    isLunchbox: false
};

/**
 * Validates a set of fields against a schema.
 * Returns an errors object { fieldName: errorCode } or {} if valid.
 */
function validateSchema(data, schema) {
    const errors = {};
    for (const [field, rules] of Object.entries(schema)) {
        for (const rule of rules) {
            if (!rule.validator(data[field])) {
                errors[field] = rule.message;
                break;
            }
        }
    }
    return errors;
}

export default function useCreateRecipe() {
    const navigate = useNavigate();

    const [currentStep, setCurrentStep] = useState(0);
    const [formData, setFormData] = useState(initialFormData);
    const [errors, setErrors] = useState({});
    const [loading, setLoading] = useState(false);
    const [submitError, setSubmitError] = useState(null);
    const [ingredientDraft, setIngredientDraft] = useState(emptyIngredientDraft);
    const [editingIngredientIndex, setEditingIngredientIndex] = useState(null);
    const [ingredientDraftErrors, setIngredientDraftErrors] = useState({});
    // Client-side only: allergens per ingredientId, learned from autocomplete search results.
    // Used to compute a live allergen preview without resubmitting them to the backend.
    const [ingredientAllergensById, setIngredientAllergensById] = useState({});
    const [stepDraft, setStepDraft] = useState(emptyStepDraft);
    const [editingStepIndex, setEditingStepIndex] = useState(null);
    const [stepDraftErrors, setStepDraftErrors] = useState({});

    const isLocaleStep = currentStep === 0;
    const wizardStep = currentStep;
    const totalSteps = TOTAL_STEPS;

    const hasEnteredData = formData.title.trim() !== '' ||
        formData.description.trim() !== '' ||
        formData.ingredients.length > 0 ||
        formData.steps.length > 0;

    const updateField = (field, valueOrUpdater) => {
        setFormData(prev => ({
            ...prev,
            [field]: typeof valueOrUpdater === 'function' ? valueOrUpdater(prev[field]) : valueOrUpdater
        }));

        if (errors[field]) {
            setErrors(prev => { 
                const e = { ...prev };
                delete e[field];
                return e
            });
        }
    };

    // -- Ingredient Handlers -------------------------------------------------

    const updateIngredientDraft = (field, value) => {
        setIngredientDraft(prev => ({ ...prev, [field]: value }));

        if (ingredientDraftErrors[field]) {
            setIngredientDraftErrors(prev => ({ ...prev, [field]: false }));
        }
    };

    const registerIngredientAllergens = (ingredientId, allergens) => {
        setIngredientAllergensById(prev => ({ ...prev, [ingredientId]: allergens ?? [] }));
    };

    // Distinct allergens across the ingredients added so far, for the live wizard preview.
    const previewAllergens = useMemo(() => {
        const uniqueAllergens = new Map();
        for (const ingredient of formData.ingredients) {
            const allergens = ingredientAllergensById[ingredient.ingredientId] ?? [];
            for (const allergen of allergens) {
                uniqueAllergens.set(allergen.id, allergen);
            }
        }
        return Array.from(uniqueAllergens.values());
    }, [formData.ingredients, ingredientAllergensById]);

    const selectIngredientForEdit = (index) => {
        setIngredientDraft({ ...formData.ingredients[index] });
        setEditingIngredientIndex(index);
        setIngredientDraftErrors({});
    };

    const cancelIngredientEdit = () => {
        setIngredientDraft(emptyIngredientDraft);
        setEditingIngredientIndex(null);
        setIngredientDraftErrors({});
    };

    const saveIngredientDraft = () => {
        const fieldErrors = validators.ingredientFieldErrors([ingredientDraft])[0];
        if (Object.values(fieldErrors).some(Boolean)) {
            setIngredientDraftErrors(fieldErrors);
            return false;
        }

        setFormData(prev => {
            const ingredients = [...prev.ingredients];
            if (editingIngredientIndex !== null) {
                ingredients[editingIngredientIndex] = ingredientDraft;
            } else {
                ingredients.push(ingredientDraft);
            }
            return { ...prev, ingredients };
        });

        if (errors.ingredients) {
            setErrors(prev => {
                const e = { ...prev };
                delete e.ingredients;
                return e;
            });
        }

        setIngredientDraft(emptyIngredientDraft);
        setEditingIngredientIndex(null);
        setIngredientDraftErrors({});
        return true;
    };

    const removeIngredient = (index) => {
        setFormData(prev => ({
            ...prev,
            ingredients: prev.ingredients.filter((_, i) => i !== index)
        }));

        if (editingIngredientIndex === index) {
            cancelIngredientEdit();
        } else if (editingIngredientIndex !== null && index < editingIngredientIndex) {
            setEditingIngredientIndex(prev => prev - 1);
        }
    };

    // -- Step Handlers -------------------------------------------------

    const updateStepDraft = (field, value) => {
        setStepDraft(prev => ({ ...prev, [field]: value }));

        if (stepDraftErrors[field]) {
            setStepDraftErrors(prev => ({ ...prev, [field]: false }));
        }
    };

    const selectStepForEdit = (index) => {
        setStepDraft({ ...formData.steps[index] });
        setEditingStepIndex(index);
        setStepDraftErrors({});
    };

    const cancelStepEdit = () => {
        setStepDraft(emptyStepDraft);
        setEditingStepIndex(null);
        setStepDraftErrors({});
    };

    const saveStepDraft = () => {
        const fieldErrors = validators.stepFieldErrors([stepDraft])[0];
        if (Object.values(fieldErrors).some(Boolean)) {
            setStepDraftErrors(fieldErrors);
            return false;
        }

        setFormData(prev => {
            const steps = [...prev.steps];
            if (editingStepIndex !== null) {
                steps[editingStepIndex] = stepDraft;
            } else {
                steps.push({ ...stepDraft, stepNumber: prev.steps.length + 1 });
            }
            return { ...prev, steps };
        });

        if (errors.steps) {
            setErrors(prev => {
                const e = { ...prev };
                delete e.steps;
                return e;
            });
        }

        setStepDraft(emptyStepDraft);
        setEditingStepIndex(null);
        setStepDraftErrors({});
        return true;
    };

    const removeStep = (index) => {
        setFormData(prev => ({
            ...prev,
            steps: prev.steps.filter((_, i) => i !== index)
        }));

        if (editingStepIndex === index) {
            cancelStepEdit();
        } else if (editingStepIndex !== null && index < editingStepIndex) {
            setEditingStepIndex(prev => prev - 1);
        }
    };

    // -- Navigation Handlers -------------------------------------------------

    const nextStep = () => {
        // Step 0 has no specific validation, we can skip it
        if (currentStep === 0) {
            setCurrentStep(1);
            return true;
        }

        const schema = FORM_STEP_SCHEMAS[currentStep];
        const stepErrors = validateSchema(formData, schema);

        if (Object.keys(stepErrors).length > 0) {
            setErrors(stepErrors);
            return;
        }

        setErrors({});
        setCurrentStep(prev => Math.min(prev + 1, TOTAL_STEPS));
        return true;
    };

    const prevStep = () => {
        setErrors({});
        setCurrentStep(prev => Math.max(prev - 1, 0));
    };

    // Resets step 1+ data and applies the newly selected locale.
    const applyLocaleChange = (newLocale) => {
        setFormData({ ...initialFormData, locale: newLocale });
        setErrors({});
        setIngredientDraft(emptyIngredientDraft);
        setEditingIngredientIndex(null);
        setIngredientDraftErrors({});
        setIngredientAllergensById({});
        setStepDraft(emptyStepDraft);
        setEditingStepIndex(null);
        setStepDraftErrors({});
    };

    // -- Submission Handler -------------------------------------------------

    const submit = async () => {
        // Validate all steps before submission
        const fullErrors = validateSchema(formData, recipeFullValidationSchema);
        if (Object.keys(fullErrors).length > 0) {
            setErrors(fullErrors);
            return false;
        }

        setLoading(true);
        setSubmitError(null);

        try {
            // Backend's RecipeStepRequest has no `id` field; the wizard's step draft carries one
            // (used to distinguish new/existing steps when editing) but it must not be sent here.
            const payload = {
                ...formData,
                steps: formData.steps.map(step => ({
                    stepNumber: step.stepNumber,
                    title: step.title,
                    description: step.description,
                    durationMinutes: step.durationMinutes,
                    type: step.type,
                    imagePath: step.imagePath
                }))
            };
            const result = await RecipeService.createRecipe(payload);

            if (result.success) {
                navigate(ROUTES.RECIPE_DETAIL.replace(':id', result.data.id));
                return true;                
            } else {
                setSubmitError(result.error?.message || result.error?.code || 'An error occurred while creating the recipe');
                return false;
            }
        } catch (err) {
            setSubmitError(err.message || 'An error occurred while creating the recipe');
            return false;
        } finally {
            setLoading(false);
        }
    };

    return {
        currentStep,
        wizardStep,
        totalSteps: TOTAL_STEPS,
        isLocaleStep,
        hasEnteredData,
        formData,
        errors,
        ingredientDraft,
        ingredientDraftErrors,
        editingIngredientIndex,
        loading,
        submitError,
        updateField,
        updateIngredientDraft,
        selectIngredientForEdit,
        cancelIngredientEdit,
        saveIngredientDraft,
        removeIngredient,
        registerIngredientAllergens,
        previewAllergens,
        stepDraft,
        stepDraftErrors,
        editingStepIndex,
        updateStepDraft,
        selectStepForEdit,
        cancelStepEdit,
        saveStepDraft,
        removeStep,
        nextStep,
        prevStep,
        applyLocaleChange,
        submit
    };

}