import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate, useParams, useSearchParams } from "react-router-dom";
import RecipeService from "../services/RecipeService";
import { recipeDetailPath } from "../utils/recipePaths";
import { SUPPORTED_LOCALES } from "../constants";
import { recipeTitleValidationRules } from "../validation/fields/title";
import validators from "../../../utils/validation/validators";

const TOTAL_STEPS = 2;
const FIRST_STEP = 1;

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

const emptyFormData = { locale: null, title: '', description: '', steps: [] };
const emptyReference = { locale: null, title: '', description: '', steps: [] };

export default function useAddRecipeTranslation() {
    const { t } = useTranslation("recipes");
    const navigate = useNavigate();
    const { id } = useParams();
    const [searchParams] = useSearchParams();
    const targetLocale = searchParams.get('locale');
    const refLocale = searchParams.get('ref');

    const [recipeLoading, setRecipeLoading] = useState(true);
    const [recipeError, setRecipeError] = useState(null);

    const [currentStep, setCurrentStep] = useState(FIRST_STEP);
    const [formData, setFormData] = useState(emptyFormData);
    const [reference, setReference] = useState(emptyReference);
    const [errors, setErrors] = useState({});
    const [stepErrors, setStepErrors] = useState([]);
    const [loading, setLoading] = useState(false);
    const [submitError, setSubmitError] = useState(null);

    useEffect(() => {
        let cancelled = false;

        const isSupportedLocale = SUPPORTED_LOCALES.some(l => l.value === targetLocale);
        if (!targetLocale || !isSupportedLocale) {
            alert(t("recipeAddTranslation.errors.unsupportedLocale"));
            navigate(recipeDetailPath(id, refLocale));
            return;
        }

        setRecipeLoading(true);
        setRecipeError(null);

        RecipeService.getRecipe(id, refLocale || undefined).then(result => {
            if (cancelled) return;

            if (!result.success) {
                setRecipeError(result.error?.message || 'Failed to load recipe');
                setRecipeLoading(false);
                return;
            }

            const recipe = result.data;
            const availableLocales = recipe.availableLocales ?? [];

            if (availableLocales.includes(targetLocale)) {
                // Already translated in the meantime (e.g. from another tab) -- nothing to add.
                alert(t("recipeAddTranslation.errors.alreadyTranslated"));
                navigate(recipeDetailPath(id, refLocale));
                return;
            }

            setFormData({
                locale: targetLocale,
                title: '',
                description: '',
                steps: recipe.steps.map(step => ({ stepId: step.id, title: '', description: '' }))
            });

            setReference({
                locale: recipe.translation.locale,
                title: recipe.translation.title,
                description: recipe.translation.description ?? '',
                steps: recipe.steps.map(step => ({
                    stepId: step.id,
                    title: step.title ?? '',
                    description: step.description ?? ''
                }))
            });

            setStepErrors(recipe.steps.map(() => ({})));
            setRecipeLoading(false);
        });

        return () => { cancelled = true; };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [id, targetLocale]);

    const updateField = (field, value) => {
        setFormData(prev => ({ ...prev, [field]: value }));

        if (errors[field]) {
            setErrors(prev => {
                const e = { ...prev };
                delete e[field];
                return e;
            });
        }
    };

    const updateStepTranslation = (index, field, value) => {
        setFormData(prev => {
            const steps = [...prev.steps];
            steps[index] = { ...steps[index], [field]: value };
            return { ...prev, steps };
        });

        if (stepErrors[index]?.[field]) {
            setStepErrors(prev => {
                const next = [...prev];
                next[index] = { ...next[index], [field]: false };
                return next;
            });
        }
    };

    const nextStep = () => {
        const stepErrorsResult = validateSchema(formData, { title: recipeTitleValidationRules });
        if (Object.keys(stepErrorsResult).length > 0) {
            setErrors(stepErrorsResult);
            return;
        }
        setErrors({});
        setCurrentStep(2);
    };

    const prevStep = () => {
        setCurrentStep(FIRST_STEP);
    };

    const validateSteps = () => {
        const fieldErrors = formData.steps.map(step => ({
            description: !validators.required(step.description)
        }));
        setStepErrors(fieldErrors);
        return fieldErrors.every(e => !e.description);
    };

    const submit = async () => {
        if (!validateSteps()) return false;

        setLoading(true);
        setSubmitError(null);

        try {
            const result = await RecipeService.addRecipeTranslation(id, {
                locale: formData.locale,
                title: formData.title,
                description: formData.description,
                steps: formData.steps.map(({ stepId, title, description }) => ({ stepId, title, description }))
            });

            if (!result.success) {
                setSubmitError(result.error?.message || result.error?.code || 'An error occurred while adding the translation');
                return false;
            }

            navigate(recipeDetailPath(id, targetLocale));
            return true;

        } catch (err) {
            setSubmitError(err.message || 'An error occurred while adding the translation');
            return false;
        } finally {
            setLoading(false);
        }
    };

    return {
        recipeId: id,
        recipeLoading,
        recipeError,
        currentStep,
        totalSteps: TOTAL_STEPS,
        firstStep: FIRST_STEP,
        formData,
        reference,
        errors,
        stepErrors,
        loading,
        submitError,
        updateField,
        updateStepTranslation,
        nextStep,
        prevStep,
        submit,
        refLocale
    };
}