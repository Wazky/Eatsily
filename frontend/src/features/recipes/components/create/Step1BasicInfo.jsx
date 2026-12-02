import { useTranslation } from "react-i18next";
import { upperFirst, validationMessage } from "../../../../utils/helpers";
import ImageUploadField from "./ImageUploadField";

const DIFFICULTY_OPTIONS = [
    { value: 'none',   labelKey: 'recipeLabels.difficulty.none' },
    { value: 'easy',   labelKey: 'recipeLabels.difficulty.easy' },
    { value: 'medium', labelKey: 'recipeLabels.difficulty.medium' },
    { value: 'hard',   labelKey: 'recipeLabels.difficulty.hard' }
];

export default function Step1BasicInfo({ formData, errors, updateField }) {
    const { t } = useTranslation("recipes");

    return (
        <div className="wizard-step-content">

            {/* Cover Image */}
            <div className="mb-3">
                <WizardFormGroup
                    labelTitle={t("recipeLabels.image")}
                >
                    <ImageUploadField
                        imagePath={formData.imagePath}
                        onChange={(path) => updateField("imagePath", path)}
                    />
                </WizardFormGroup>
            </div>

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
            </div>

            {/* Description */}
            <div className="mb-3">
                <WizardFormGroup 
                    labelTitle={t("recipeLabels.description")}
                >
                    <textarea
                        className={`form-control aa-input ${errors.description ? 'is-invalid' : ''}`}
                        rows={4}
                        placeholder={t("recipeCreate.wizard.form.placeholders.description")}
                        value={formData.description}
                        onChange={(e) => updateField("description", e.target.value)}
                    />

                    {errors.description && <ErrorMessage error={errors.description} />}

                </WizardFormGroup>                
            </div>

            {/* Difficulty and Servings */}
            <div className="row g-3 mb-3">
                <div className="col-md-9">

                    {/* Difficulty */}
                    <WizardFormGroup
                        labelTitle={t("recipeLabels.difficulty.label")}
                    >
                        <div className="difficulty-group">
                            {DIFFICULTY_OPTIONS.map(option => (
                                <button
                                    key={option.value}
                                    type="button"
                                    className={`difficulty-btn difficulty-btn--${option.value} ${formData.difficulty === option.value ? 'is-active' : ''}`}
                                    onClick={() => updateField('difficulty', option.value)}
                                >
                                    {t(option.labelKey)}
                                </button>
                            ))}
                        </div>
                    </WizardFormGroup>
                </div>

                {/* Servings */}
                <div className="col-md-3">
                    <WizardFormGroup
                        labelTitle={t("recipeLabels.servings")}
                        required
                    >
                        <div className="servings-stepper">
                            <button
                                type="button"
                                className="servings-stepper__btn"
                                onClick={() => updateField('servings', s => Math.max(1, (s || 1) - 1))}
                            >
                                <i className="bi bi-dash"></i>
                            </button>

                            <input
                                type="number"
                                className={`form-control aa-input servings-stepper__input ${errors.servings ? 'is-invalid' : ''}`}
                                min={1}
                                value={formData.servings}
                                onChange={e => updateField('servings', parseInt(e.target.value))}
                            />

                            <button
                                type="button"
                                className="servings-stepper__btn"
                                onClick={() => updateField('servings', s => (s || 0) + 1)}
                            >
                                <i className="bi bi-plus"></i>
                            </button>
                        </div>

                        {errors.servings && <ErrorMessage error={errors.servings} />}

                    </WizardFormGroup>
                </div>

            </div>

        </div>
    );
}

export function WizardFormGroup({
    labelClasses = '',
    labelTitle = '',
    required = false,
    children
}) {
    const { t } = useTranslation("recipes");
    return (
        <div className="form-group">

            <label className={`form-label aa-label ${labelClasses}`}>
                {t(labelTitle)}
                {required && <span className="aa-required">*</span>}
            </label>

            {children}

        </div>
    );
}

export function ErrorMessage({ error }) {
    const { t } = useTranslation();
    return (
    <div className="invalid-feedback">
        {upperFirst(
            validationMessage(t, error)
        )}
    </div>     
    );
}