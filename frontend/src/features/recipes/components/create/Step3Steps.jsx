import { useTranslation } from "react-i18next";
import { validationMessage } from "../../../../utils/helpers";
import ImageUploadField from "./ImageUploadField";
import MediaService from "../../../../services/media/MediaService";

const STEP_TYPES = [
    { value: 'PREPARATION', labelKey: 'stepLabels.type.preparation' },
    { value: 'COOKING', labelKey: 'stepLabels.type.cooking' },
    { value: 'WAIT', labelKey: 'stepLabels.type.wait' }
];

export default function Step3Steps({
    formData,
    errors,
    stepDraft,
    stepDraftErrors,
    editingStepIndex,
    updateStepDraft,
    selectStepForEdit,
    cancelStepEdit,
    saveStepDraft,
    removeStep
}) {
    const { t } = useTranslation("recipes");
    const isEditing = editingStepIndex !== null;

    return (
    <div className="wizard-step-content">

        {errors.steps && (
            <div className="aa-alert aa-alert--error mb-3">
                <i className="bi bi-exclamation-circle"></i>
                {validationMessage(t, errors.steps)}
            </div>
        )}

        <div className="step-columns">

            {/* Step Form (add / edit) */}
            <div className="step-columns__form">
                <div className="step-form">

                    <span className="aa-label">{t('stepLabels.title')}</span>
                    <input
                        type="text"
                        className="form-control aa-input mb-2"
                        placeholder={t('recipeCreate.wizard.form.placeholders.stepTitle')}
                        value={stepDraft.title}
                        onChange={e => updateStepDraft('title', e.target.value)}
                    />

                    <span className="aa-label">
                        {t('stepLabels.instruction')}
                        <span className="aa-required">*</span>
                    </span>
                    <textarea
                        className={`form-control aa-input mb-2 ${stepDraftErrors.description ? 'is-invalid' : ''}`}
                        rows={3}
                        placeholder={t('recipeCreate.wizard.form.placeholders.instruction')}
                        value={stepDraft.description}
                        onChange={e => updateStepDraft('description', e.target.value)}
                    />

                    <span className="aa-label">{t('recipeLabels.image')}</span>
                    <ImageUploadField
                        className="mb-2"
                        imagePath={stepDraft.imagePath}
                        onChange={(path) => updateStepDraft('imagePath', path)}
                    />

                    <div className="step-form__row">

                        <div className="step-form__type">
                            <span className="aa-label">{t('stepLabels.type.label')}</span>
                            <div className="step-type-group">
                                {STEP_TYPES.map(option => (
                                    <button
                                        key={option.value}
                                        type="button"
                                        className={`step-type-btn step-type-btn--${option.value.toLowerCase()} ${stepDraft.type === option.value ? 'is-active' : ''}`}
                                        onClick={() => updateStepDraft('type', option.value)}
                                    >
                                        {t(option.labelKey)}
                                    </button>
                                ))}
                            </div>
                        </div>

                        <div className="step-form__duration">
                            <span className="aa-label">{t('stepLabels.duration')}</span>
                            <div className="input-group">
                                <input
                                    type="number"
                                    className={`form-control aa-input ${stepDraftErrors.duration ? 'is-invalid' : ''}`}
                                    min={0}
                                    placeholder="0"
                                    value={stepDraft.durationMinutes}
                                    onChange={e => updateStepDraft('durationMinutes', e.target.value)}
                                />
                                <span className="input-group-text aa-input-addon">min</span>
                            </div>
                            {stepDraftErrors.duration && (
                                <span className="step-form__duration-error">
                                    {t('recipeCreate.wizard.form.errors.waitDuration')}
                                </span>
                            )}
                        </div>

                        <div className="step-form__actions">
                            {isEditing && (
                                <button
                                    type="button"
                                    className="aa-btn-icon"
                                    onClick={cancelStepEdit}
                                    title={t('recipeCreate.wizard.nav.cancel')}
                                >
                                    <i className="bi bi-x-lg"></i>
                                </button>
                            )}
                            <button
                                type="button"
                                className="btn aa-primary step-form__submit"
                                onClick={saveStepDraft}
                            >
                                <i className={`bi ${isEditing ? 'bi-check-lg' : 'bi-plus-lg'}`}></i>
                                {isEditing ? t('recipeCreate.wizard.actions.save') : t('recipeCreate.wizard.actions.addStep')}
                            </button>
                        </div>

                    </div>

                </div>
            </div>

            {/* Added Steps (read-only, click to edit) */}
            <div className="step-columns__list">
                {formData.steps.length > 0 ? (
                    <ol className="step-list step-list--wizard">
                        {formData.steps.map((step, index) => (
                            <StepListItem
                                key={index}
                                index={index}
                                step={step}
                                isEditing={editingStepIndex === index}
                                onSelect={() => selectStepForEdit(index)}
                                onRemove={() => removeStep(index)}
                            />
                        ))}
                    </ol>
                ) : (
                    <p className="step-columns__empty">{t('recipeDetail.stepsTab.empty')}</p>
                )}
            </div>

        </div>

    </div>
    );
}

function StepListItem({ index, step, isEditing, onSelect, onRemove }) {
    const { t } = useTranslation("recipes");
    const typeOption = STEP_TYPES.find(o => o.value === step.type);
    // Existing steps are mapped with title/description defaulting to '' (see
    // mapRecipeToFormData in useEditRecipe) -- a translated step always has a non-empty
    // description (required by the form), so an empty one here only ever means this step
    // has no translation yet for the locale being edited. New, not-yet-saved steps never hit
    // this: their draft only joins formData.steps (via saveStepDraft) once description is filled.
    const isUntranslated = step.id != null && !step.description;

    return (
    <li
        className={`step-list__item ${isEditing ? 'step-list__item--editing' : ''} ${isUntranslated ? 'step-list__item--untranslated' : ''}`}
        onClick={onSelect}
    >
        <div className="step-list__number">
            {index + 1}
        </div>

        <div className="step-list__content">
            {isUntranslated ? (
                <div className="step-list__untranslated">
                    <i className="bi bi-translate" />
                    <span>{t('recipeCreate.wizard.form.notTranslated')}</span>
                </div>
            ) : (
                <>
                    {step.title && (
                        <h4 className="step-list__title">{step.title}</h4>
                    )}
                    <p className="step-list__description">{step.description}</p>
                </>
            )}

            <div className="step-list__meta">
                {typeOption && (
                    <span className={`step-list__type-badge step-list__type-badge--${step.type.toLowerCase()}`}>
                        {t(typeOption.labelKey)}
                    </span>
                )}
                {step.durationMinutes > 0 && (
                    <span className="step-list__duration">{step.durationMinutes} min</span>
                )}
            </div>
        </div>

        {step.imagePath && (
            <img
                className="step-list__image"
                src={MediaService.getImageUrl(step.imagePath)}
                alt=""
            />
        )}

        <button
            type="button"
            className="aa-btn-icon aa-btn-icon--danger wizard-list__delete-btn"
            onClick={(e) => { e.stopPropagation(); onRemove(); }}
            title={t('recipeCreate.wizard.actions.remove')}
        >
            <i className="bi bi-trash"></i>
        </button>
    </li>
    );
}