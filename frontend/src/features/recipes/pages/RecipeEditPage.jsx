import { useTranslation } from "react-i18next";
import { useNavigate, useParams } from "react-router-dom";
import { recipeDetailPath } from "../utils/recipePaths";
import WizardStepper from "../components/create/wizard/WizardStepper";
import Step1BasicInfo from "../components/create/Step1BasicInfo";
import Step2Ingredients from "../components/create/Step2Ingredients";
import Step3Steps from "../components/create/Step3Steps";
import Step4Publish from "../components/create/Step4Publish";
import WizardNav from "../components/create/wizard/WizardNav";
import useEditRecipe from "../hooks/useEditRecipe";
import ConfirmModal from "../../../shared/components/ConfirmModal";

const EDIT_RECIPE_STEP_LABELS = [
    "recipeCreate.stepLabels.step1",
    "recipeCreate.stepLabels.step2",
    "recipeCreate.stepLabels.step3",
    "recipeCreate.stepLabels.step4"
];

export default function RecipeEditPage() {
    const { t } = useTranslation("recipes");
    const navigate = useNavigate();
    const { id } = useParams();

    const {
        recipeLoading,
        recipeError,
        currentStep,
        wizardStep,
        totalSteps,
        firstStep,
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
    } = useEditRecipe();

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

    const stepProps = { formData, errors, updateField };

    return (
    <div className="page-container">
        <div className="wizard-container">

            <WizardStepper
                currentStep={wizardStep}
                totalSteps={totalSteps}
                stepLabels={EDIT_RECIPE_STEP_LABELS}
            />

            <div className="wizard-card">

                <div className="wizard-card__header">
                    <h2 className="wizard-card__title">
                        {t(EDIT_RECIPE_STEP_LABELS[wizardStep - 1])}
                    </h2>
                </div>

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
                    firstStep={firstStep}
                    onNext={nextStep}
                    onPrev={prevStep}
                    onCancel={() => navigate(recipeDetailPath(id, formData.locale))}
                    onSubmit={save}
                    loading={loading}
                />

            </div>

        </div>

        <ConfirmModal
            open={pendingStepsWarning}
            icon="bi-translate"
            variant="warning"
            title={t("confirmations.stepsAffectOtherLocales.title")}
            message={t("confirmations.stepsAffectOtherLocales.message")}
            confirmLabel={t("confirmations.stepsAffectOtherLocales.confirmLabel")}
            onConfirm={confirmSaveAfterWarning}
            onCancel={cancelStepsWarning}
        />
    </div>
    );
}