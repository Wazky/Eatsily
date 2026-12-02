import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams, useSearchParams } from "react-router-dom";
import {
    recipeCreationStep1ValidationSchema,
    recipeCreationStep2ValidationSchema,
    recipeCreationStep3ValidationSchema,
    recipeCreationStep4ValidationSchema,
    recipeFullValidationSchema
} from "../validation/recipeCreationValidationSchema";
import RecipeService from "../services/RecipeService";
import { recipeDetailPath } from "../utils/recipePaths";
import validators from "../../../utils/validation/validators";

const TOTAL_STEPS = 4;
const FIRST_STEP = 1;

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

const emptyFormData = {
    locale: null,
    title: '',
    description: '',
    difficulty: 'none',
    servings: 1,
    imagePath: null,
    ingredients: [],
    steps: [],
    isPublic: false,
    isLunchbox: false
};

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

function mapRecipeToFormData(recipe) {
    return {
        locale: recipe.translation.locale,
        title: recipe.translation.title,
        description: recipe.translation.description ?? '',
        difficulty: recipe.difficulty ? recipe.difficulty.toLowerCase() : 'none',
        servings: recipe.servings,
        imagePath: recipe.imagePath,
        // The GET response serializes these as `public`/`lunchbox` (Jackson's isXxx() -> xxx
        // convention), not `isPublic`/`isLunchbox` -- those names are only used by the write DTOs.
        isPublic: recipe.public,
        isLunchbox: recipe.lunchbox,
        ingredients: recipe.ingredients.map(ingredient => ({
            ingredientId: ingredient.ingredientId,
            ingredientName: ingredient.ingredientName,
            quantity: ingredient.quantity,
            unitId: ingredient.unitId,
            notes: ingredient.notes ?? ''
        })),
        steps: recipe.steps.map(step => ({
            id: step.id,
            stepNumber: step.stepNumber,
            title: step.title ?? '',
            description: step.description ?? '',
            durationMinutes: step.durationMinutes,
            type: step.type,
            imagePath: step.imagePath
        }))
    };
}

export default function useEditRecipe() {
    const navigate = useNavigate();
    const { id } = useParams();
    const [searchParams] = useSearchParams();
    const localeHint = searchParams.get('locale');

    const [recipeLoading, setRecipeLoading] = useState(true);
    const [recipeError, setRecipeError] = useState(null);
    const [originalSteps, setOriginalSteps] = useState([]);
    const [availableLocales, setAvailableLocales] = useState([]);

    const [currentStep, setCurrentStep] = useState(FIRST_STEP);
    const [formData, setFormData] = useState(emptyFormData);
    const [errors, setErrors] = useState({});
    const [loading, setLoading] = useState(false);
    const [submitError, setSubmitError] = useState(null);
    const [pendingStepsWarning, setPendingStepsWarning] = useState(false);

    const [ingredientDraft, setIngredientDraft] = useState(emptyIngredientDraft);
    const [editingIngredientIndex, setEditingIngredientIndex] = useState(null);
    const [ingredientDraftErrors, setIngredientDraftErrors] = useState({});
    // Client-side only: the detail response doesn't expose per-ingredient allergens (only
    // recipe-level aggregates), so this starts empty and only fills in as ingredients are
    // re-touched through the autocomplete. The live preview will look empty for untouched
    // pre-existing ingredients until then; the real allergen badge outside the wizard is unaffected.
    const [ingredientAllergensById, setIngredientAllergensById] = useState({});
    const [stepDraft, setStepDraft] = useState(emptyStepDraft);
    const [editingStepIndex, setEditingStepIndex] = useState(null);
    const [stepDraftErrors, setStepDraftErrors] = useState({});

    const wizardStep = currentStep;
    const totalSteps = TOTAL_STEPS;

    useEffect(() => {
        let cancelled = false;

        setRecipeLoading(true);
        setRecipeError(null);

        RecipeService.getRecipe(id, localeHint || undefined).then(result => {
            if (cancelled) return;

            if (result.success) {
                setFormData(mapRecipeToFormData(result.data));
                setOriginalSteps(result.data.steps);
                setAvailableLocales(result.data.availableLocales ?? []);
            } else {
                setRecipeError(result.error?.message || 'Failed to load recipe');
            }
            setRecipeLoading(false);
        });

        return () => { cancelled = true; };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [id]);

    const updateField = (field, valueOrUpdater) => {
        setFormData(prev => ({
            ...prev,
            [field]: typeof valueOrUpdater === 'function' ? valueOrUpdater(prev[field]) : valueOrUpdater
        }));

        if (errors[field]) {
            setErrors(prev => {
                const e = { ...prev };
                delete e[field];
                return e;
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
        setCurrentStep(prev => Math.max(prev - 1, FIRST_STEP));
    };

    // -- Save Handler -------------------------------------------------

    const stepsChangedStructurally = () => {
        const currentIds = new Set(formData.steps.filter(s => s.id != null).map(s => s.id));
        const hasNewSteps = formData.steps.some(s => s.id == null);
        const hasRemovedSteps = originalSteps.some(s => !currentIds.has(s.id));
        return hasNewSteps || hasRemovedSteps;
    };

    const persistChanges = async () => {
        setLoading(true);
        setSubmitError(null);

        try {
            // 1. Base fields + ingredients (full replace). Title/description/steps are required
            // by the backend's shared create/update validation but are ignored for an update,
            // so we still send the current values to satisfy it.
            const baseResult = await RecipeService.updateRecipe(id, {
                locale: formData.locale,
                title: formData.title,
                description: formData.description,
                difficulty: formData.difficulty,
                servings: formData.servings,
                isPublic: formData.isPublic,
                isLunchbox: formData.isLunchbox,
                imagePath: formData.imagePath,
                ingredients: formData.ingredients,
                steps: formData.steps.map(step => ({
                    stepNumber: step.stepNumber,
                    title: step.title,
                    description: step.description,
                    durationMinutes: step.durationMinutes,
                    type: step.type,
                    imagePath: step.imagePath
                }))
            });

            if (!baseResult.success) {
                setSubmitError(baseResult.error?.message || baseResult.error?.code || 'An error occurred while saving the recipe');
                return false;
            }

            // 2. Steps that existed before and are no longer in the list: delete.
            const currentStepIds = new Set(formData.steps.filter(s => s.id != null).map(s => s.id));
            const removedSteps = originalSteps.filter(s => !currentStepIds.has(s.id));
            for (const step of removedSteps) {
                const result = await RecipeService.deleteRecipeStep(id, step.id, formData.locale);
                if (!result.success) {
                    setSubmitError(result.error?.message || result.error?.code || 'An error occurred while saving the recipe');
                    return false;
                }
            }

            // 3. Steps that still exist: sync structural fields (number/duration/type/image).
            const existingSteps = formData.steps
                .map((step, index) => ({ ...step, stepNumber: index + 1 }))
                .filter(step => step.id != null);

            for (const step of existingSteps) {
                const result = await RecipeService.updateRecipeStep(id, step.id, {
                    stepNumber: step.stepNumber,
                    imagePath: step.imagePath,
                    durationMinutes: step.durationMinutes,
                    type: step.type
                });
                if (!result.success) {
                    setSubmitError(result.error?.message || result.error?.code || 'An error occurred while saving the recipe');
                    return false;
                }
            }

            // 4. Recipe + existing steps' text for the current locale.
            const translationResult = await RecipeService.updateRecipeTranslation(id, formData.locale, {
                title: formData.title,
                description: formData.description,
                steps: existingSteps.map(step => ({
                    stepId: step.id,
                    title: step.title,
                    description: step.description
                }))
            });

            if (!translationResult.success) {
                setSubmitError(translationResult.error?.message || translationResult.error?.code || 'An error occurred while saving the recipe');
                return false;
            }

            // 5. Brand new steps: create step + its text together.
            const newSteps = formData.steps
                .map((step, index) => ({ ...step, stepNumber: index + 1 }))
                .filter(step => step.id == null);

            for (const step of newSteps) {
                const result = await RecipeService.addRecipeStep(id, {
                    stepNumber: step.stepNumber,
                    locale: formData.locale,
                    title: step.title,
                    description: step.description,
                    durationMinutes: step.durationMinutes,
                    type: step.type,
                    imagePath: step.imagePath
                });
                if (!result.success) {
                    setSubmitError(result.error?.message || result.error?.code || 'An error occurred while saving the recipe');
                    return false;
                }
            }

            navigate(recipeDetailPath(id, formData.locale));
            return true;

        } catch (err) {
            setSubmitError(err.message || 'An error occurred while saving the recipe');
            return false;
        } finally {
            setLoading(false);
        }
    };

    const save = async () => {
        const fullErrors = validateSchema(formData, recipeFullValidationSchema);
        if (Object.keys(fullErrors).length > 0) {
            setErrors(fullErrors);
            return false;
        }

        if (stepsChangedStructurally() && availableLocales.length > 1) {
            setPendingStepsWarning(true);
            return false;
        }

        return persistChanges();
    };

    const confirmSaveAfterWarning = async () => {
        setPendingStepsWarning(false);
        return persistChanges();
    };

    const cancelStepsWarning = () => setPendingStepsWarning(false);

    return {
        recipeId: id,
        recipeLoading,
        recipeError,
        currentStep,
        wizardStep,
        totalSteps,
        firstStep: FIRST_STEP,
        formData,
        errors,
        ingredientDraft,
        ingredientDraftErrors,
        editingIngredientIndex,
        loading,
        submitError,
        pendingStepsWarning,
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
        save,
        confirmSaveAfterWarning,
        cancelStepsWarning
    };
}