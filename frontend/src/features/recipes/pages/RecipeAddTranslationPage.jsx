import { useTranslation } from "react-i18next";
import { useNavigate, useParams } from "react-router-dom";
import { recipeDetailPath } from "../utils/recipePaths";
import WizardStepper from "../components/create/wizard/WizardStepper";
import WizardNav from "../components/create/wizard/WizardNav";
import TranslateStep1BasicInfo from "../components/create/translate/TranslateStep1BasicInfo";
import TranslateStep2Steps from "../components/create/translate/TranslateStep2Steps";
import useAddRecipeTranslation from "../hooks/useAddRecipeTranslation";

const ADD_TRANSLATION_STEP_LABELS = [
    "recipeAddTranslation.stepLabels.step1",
    "recipeAddTranslation.stepLabels.step2"
];

export default function RecipeAddTranslationPage() {
    const { t } = useTranslation("recipes");
    const navigate = useNavigate();
    const { id } = useParams();

    const {
        recipeLoading,
        recipeError,
        currentStep,
        totalSteps,
        firstStep,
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
    } = useAddRecipeTranslation();

    if (recipeLoading) {
        return (
        <div className="page-container">
            <p className="loading-text">{t("recipeDetail.loading")}</p>
        </div>
        );
    }

    if (recipeError) {
        return (
        <div className="page-container">
            <p className="error-text">{t("recipeDetail.notFound")}</p>
        </div>
        );
    }

    return (
    <div className="page-container">
        <div className="wizard-container">

            <WizardStepper
                currentStep={currentStep}
                totalSteps={totalSteps}
                stepLabels={ADD_TRANSLATION_STEP_LABELS}
            />

            <div className="wizard-card">

                <div className="wizard-card__header">
                    <h2 className="wizard-card__title">
                        {t(ADD_TRANSLATION_STEP_LABELS[currentStep - 1])}
                    </h2>
                </div>

                {currentStep === 1 && (
                    <TranslateStep1BasicInfo
                        formData={formData}
                        reference={reference}
                        errors={errors}
                        updateField={updateField}
                    />
                )}

                {currentStep === 2 && (
                    <TranslateStep2Steps
                        formData={formData}
                        reference={reference}
                        stepErrors={stepErrors}
                        updateStepTranslation={updateStepTranslation}
                    />
                )}

                {submitError && (
                    <div className="aa-alert aa-alert-error mt-3">
                        <i className="bi bi-exclamation-circle"></i>
                        {t("recipeCreate.wizard.form.errors.save")}
                    </div>
                )}

                <WizardNav
                    currentStep={currentStep}
                    totalSteps={totalSteps}
                    firstStep={firstStep}
                    onNext={nextStep}
                    onPrev={prevStep}
                    onCancel={() => navigate(recipeDetailPath(id, refLocale))}
                    onSubmit={submit}
                    loading={loading}
                />

            </div>

        </div>
    </div>
    );
}