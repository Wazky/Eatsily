import { useTranslation } from "react-i18next";

export default function TranslateStep2Steps({ formData, reference, stepErrors, updateStepTranslation }) {
    const { t } = useTranslation("recipes");
    const { t: tCommon } = useTranslation("common");

    return (
        <div className="wizard-step-content">

            {formData.steps.length > 0 ? (
                <ol className="step-list step-list--wizard translate-step-list">
                    {formData.steps.map((step, index) => {
                        const refStep = reference.steps[index];
                        const stepError = stepErrors[index] || {};

                        return (
                            <li key={step.stepId} className="step-list__item translate-step-item">
                                <div className="step-list__number">{index + 1}</div>

                                <div className="step-list__content translate-step-item__content">

                                    {refStep && (
                                        <p className="translate-reference">
                                            <span className="translate-reference__label">
                                                {t("recipeAddTranslation.reference", { language: tCommon("lang." + reference.locale) })}
                                            </span>
                                            {refStep.title && (
                                                <span className="translate-reference__text translate-reference__text--title">
                                                    {refStep.title}
                                                </span>
                                            )}
                                            <span className="translate-reference__text">{refStep.description}</span>
                                        </p>
                                    )}

                                    <input
                                        type="text"
                                        className="form-control aa-input mb-2"
                                        placeholder={t('recipeCreate.wizard.form.placeholders.stepTitle')}
                                        value={step.title}
                                        onChange={e => updateStepTranslation(index, 'title', e.target.value)}
                                    />

                                    <textarea
                                        className={`form-control aa-input ${stepError.description ? 'is-invalid' : ''}`}
                                        rows={3}
                                        placeholder={t('recipeCreate.wizard.form.placeholders.instruction')}
                                        value={step.description}
                                        onChange={e => updateStepTranslation(index, 'description', e.target.value)}
                                    />

                                    {stepError.description && (
                                        <div className="invalid-feedback d-block">
                                            {t('recipeAddTranslation.errors.stepDescriptionRequired')}
                                        </div>
                                    )}

                                </div>
                            </li>
                        );
                    })}
                </ol>
            ) : (
                <p className="step-columns__empty">{t('recipeDetail.stepsTab.empty')}</p>
            )}

        </div>
    );
}