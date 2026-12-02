import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import WizardStepper from "../components/create/wizard/WizardStepper";
import Step0Locale from "../components/create/Step0Locale";
import Step1BasicInfo from "../components/create/Step1BasicInfo";
import Step2Ingredients from "../components/create/Step2Ingredients";
import Step3Steps from "../components/create/Step3Steps";
import Step4Publish from "../components/create/Step4Publish";
import WizardNav from "../components/create/wizard/WizardNav";
import useCreateRecipe from "../hooks/useCreateRecipe";
import ConfirmModal from "../../../shared/components/ConfirmModal";

const CREATE_RECIPE_STEP_LABELS = [
    "recipeCreate.stepLabels.step1",
    "recipeCreate.stepLabels.step2",
    "recipeCreate.stepLabels.step3",
    "recipeCreate.stepLabels.step4"
];

export default function RecipeCreatePage() {
    const { t } = useTranslation("recipes");
    const navigate = useNavigate();

    const {
        currentStep,
        wizardStep,
        totalSteps,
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
    } = useCreateRecipe();

    const stepProps = { formData, errors, updateField };

    const [pendingLocale, setPendingLocale] = useState(null);

    const handleSelectLocale = (newLocale) => {
        if (newLocale === formData.locale) return;
        if (hasEnteredData) {
            setPendingLocale(newLocale);
            return;
        }
        applyLocaleChange(newLocale);
    };

    return (
    <div className="page-container">        
        <div className="wizard-container">

            <WizardStepper
                currentStep={wizardStep}
                totalSteps={totalSteps}
                stepLabels={CREATE_RECIPE_STEP_LABELS}
            />

            <div className="wizard-card">

                <div className="wizard-card__header">
                    <h2 className="wizard-card__title">
                        {t(CREATE_RECIPE_STEP_LABELS[wizardStep - 1])}
                    </h2>
                </div>

                {isLocaleStep && (
                    <Step0Locale
                        formData={formData}
                        onSelectLocale={handleSelectLocale}
                    />
                )}

                {wizardStep === 1 && (
                    <Step1BasicInfo {...stepProps} />
                )}

                {wizardStep === 2 && (
                    <Step2Ingredients
                        {...stepProps}
                        ingredientDraft={ingredientDraft}
                        ingredientDraftErrors={ingredientDraftErrors}
                        editingIngredientIndex={editingIngredientIndex}
                        updateIngredientDraft={updateIngredientDraft}
                        selectIngredientForEdit={selectIngredientForEdit}
                        cancelIngredientEdit={cancelIngredientEdit}
                        saveIngredientDraft={saveIngredientDraft}
                        removeIngredient={removeIngredient}
                        registerIngredientAllergens={registerIngredientAllergens}
                        previewAllergens={previewAllergens}
                    />
                )}

                {wizardStep === 3 && (
                    <Step3Steps
                        {...stepProps}
                        stepDraft={stepDraft}
                        stepDraftErrors={stepDraftErrors}
                        editingStepIndex={editingStepIndex}
                        updateStepDraft={updateStepDraft}
                        selectStepForEdit={selectStepForEdit}
                        cancelStepEdit={cancelStepEdit}
                        saveStepDraft={saveStepDraft}
                        removeStep={removeStep}
                    />
                )}

                {wizardStep === 4 && (
                    <Step4Publish {...stepProps} />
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
                    onNext={nextStep}
                    onPrev={prevStep}
                    onCancel={() => navigate(ROUTES.MY_RECIPES)}
                    onSubmit={submit}
                    loading={loading}
                />

            </div>

        </div>

        <ConfirmModal
            open={pendingLocale !== null}
            icon="bi-translate"
            variant="warning"
            title={t("confirmations.changeLocale.title")}
            message={t("confirmations.changeLocale.message")}
            confirmLabel={t("confirmations.changeLocale.confirmLabel")}
            onConfirm={() => {
                applyLocaleChange(pendingLocale);
                setPendingLocale(null);
            }}
            onCancel={() => setPendingLocale(null)}
        />
    </div>
    );
}