import { useTranslation } from "react-i18next";
import { WizardFormGroup, ErrorMessage } from "../Step1BasicInfo";

export default function TranslateStep1BasicInfo({ formData, reference, errors, updateField }) {
    const { t } = useTranslation("recipes");
    const { t: tCommon } = useTranslation("common");

    return (
        <div className="wizard-step-content">

            {/* Title */}
            <div className="mb-3">
                <WizardFormGroup
                    labelTitle={t("recipeLabels.title")}
                    required
                >
                    <input
                        type="text"
                        className={`form-control aa-input ${errors.title ? 'is-invalid' : ''}`}
                        placeholder={t("recipeCreate.wizard.form.placeholders.title")}
                        value={formData.title}
                        onChange={(e) => updateField("title", e.target.value)}
                    />

                    {errors.title && <ErrorMessage error={errors.title} />}

                </WizardFormGroup>

                <p className="translate-reference">
                    <span className="translate-reference__label">
                        {t("recipeAddTranslation.reference", { language: tCommon("lang." + reference.locale) })}
                    </span>
                    <span className="translate-reference__text">{reference.title}</span>
                </p>
            </div>

            {/* Description */}
            <div className="mb-3">
                <WizardFormGroup
                    labelTitle={t("recipeLabels.description")}
                >
                    <textarea
                        className="form-control aa-input"
                        rows={4}
                        placeholder={t("recipeCreate.wizard.form.placeholders.description")}
                        value={formData.description}
                        onChange={(e) => updateField("description", e.target.value)}
                    />
                </WizardFormGroup>

                {reference.description && (
                    <p className="translate-reference">
                        <span className="translate-reference__label">
                            {t("recipeAddTranslation.reference", { language: tCommon("lang." + reference.locale) })}
                        </span>
                        <span className="translate-reference__text">{reference.description}</span>
                    </p>
                )}
            </div>

        </div>
    );
}