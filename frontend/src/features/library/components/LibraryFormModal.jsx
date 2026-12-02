import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import LibraryIcon from "./LibraryIcon";
import { LIBRARY_ICONS, LIBRARY_COLORS, DEFAULT_LIBRARY_ICON, DEFAULT_LIBRARY_COLOR } from "../constants";

const NAME_MAX_LENGTH = 60;
const DESCRIPTION_MAX_LENGTH = 500;

function toFormData(library) {
    return {
        name: library?.name ?? '',
        description: library?.description ?? '',
        icon: library?.icon ?? DEFAULT_LIBRARY_ICON,
        color: library?.color ?? DEFAULT_LIBRARY_COLOR,
        public: library?.public ?? false
    };
}

export default function LibraryFormModal({ library, onSubmit, onClose }) {
    const { t } = useTranslation("library");
    const { t: tCommon } = useTranslation("common");
    const isEdit = library != null;

    const [formData, setFormData] = useState(() => toFormData(library));
    const [nameError, setNameError] = useState(false);
    const [submitError, setSubmitError] = useState(false);
    const [saving, setSaving] = useState(false);

    useEffect(() => {
        const onKey = e => e.key === 'Escape' && onClose();
        document.addEventListener('keydown', onKey);

        return () => document.removeEventListener('keydown', onKey);
    }, [onClose]);

    const updateField = (field, value) => {
        setFormData(prev => ({ ...prev, [field]: value }));
        if (field === 'name') setNameError(false);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const name = formData.name.trim();
        if (name === '') {
            setNameError(true);
            return;
        }

        setSaving(true);
        setSubmitError(false);

        try {
            await onSubmit({
                ...formData,
                name,
                description: formData.description.trim() || null
            });
        } catch {
            setSubmitError(true);
            setSaving(false);
        }
    };

    return (
    <div className="aa-modal-overlay" onClick={onClose}>
        <form
            className="aa-modal aa-modal--primary library-form"
            role="dialog"
            aria-modal="true"
            aria-labelledby="library-form-title"
            onClick={e => e.stopPropagation()}
            onSubmit={handleSubmit}
            noValidate>

            <button
                type="button"
                className="aa-modal__close"
                onClick={onClose}
                aria-label={tCommon('actions.close')}>
                <i className="bi bi-x-lg"></i>
            </button>

            <div className="library-form__header">
                <LibraryIcon icon={formData.icon} color={formData.color} size="lg" />
                <h3 id="library-form-title" className="aa-modal__title">
                    {isEdit ? t("form.editTitle") : t("form.createTitle")}
                </h3>
            </div>

            <div className="library-form__body">

                {/* Name */}
                <div className="library-form__field">
                    <label className="aa-label" htmlFor="library-name">
                        {t("form.name")}<span className="aa-required">*</span>
                    </label>
                    <input
                        id="library-name"
                        type="text"
                        className={`form-control aa-input ${nameError ? 'is-invalid' : ''}`}
                        placeholder={t("form.namePlaceholder")}
                        maxLength={NAME_MAX_LENGTH}
                        value={formData.name}
                        onChange={e => updateField('name', e.target.value)}
                        autoFocus
                    />
                    <div className="library-form__hint">
                        <span className="library-form__error">{nameError && t("form.nameRequired")}</span>
                        <span>{formData.name.length}/{NAME_MAX_LENGTH}</span>
                    </div>
                </div>

                {/* Description */}
                <div className="library-form__field">
                    <label className="aa-label" htmlFor="library-description">{t("form.description")}</label>
                    <textarea
                        id="library-description"
                        className="form-control aa-input"
                        rows={3}
                        placeholder={t("form.descriptionPlaceholder")}
                        maxLength={DESCRIPTION_MAX_LENGTH}
                        value={formData.description}
                        onChange={e => updateField('description', e.target.value)}
                    />
                    <div className="library-form__hint">
                        <span></span>
                        <span>{formData.description.length}/{DESCRIPTION_MAX_LENGTH}</span>
                    </div>
                </div>

                {/* Icon */}
                <div className="library-form__field">
                    <span className="aa-label">{t("form.icon")}</span>
                    <div className="library-form__options">
                        {Object.entries(LIBRARY_ICONS).map(([key, iconClass]) => (
                            <button
                                key={key}
                                type="button"
                                className={`library-form__icon-option ${formData.icon === key ? 'is-selected' : ''}`}
                                onClick={() => updateField('icon', key)}
                                aria-pressed={formData.icon === key}
                                aria-label={t(`icons.${key}`)}
                                title={t(`icons.${key}`)}>
                                <i className={`bi ${iconClass}`}></i>
                            </button>
                        ))}
                    </div>
                </div>

                {/* Color */}
                <div className="library-form__field">
                    <span className="aa-label">{t("form.color")}</span>
                    <div className="library-form__options library-form__options--colors">
                        {Object.entries(LIBRARY_COLORS).map(([key, color]) => (
                            <button
                                key={key}
                                type="button"
                                className={`library-form__color-option ${formData.color === key ? 'is-selected' : ''}`}
                                style={{ background: color, outlineColor: color }}
                                onClick={() => updateField('color', key)}
                                aria-pressed={formData.color === key}
                                aria-label={t(`colors.${key}`)}
                                title={t(`colors.${key}`)}>
                                {formData.color === key && <i className="bi bi-check-lg"></i>}
                            </button>
                        ))}
                    </div>
                </div>

                {/* Visibility */}
                <div className="library-form__field">
                    <span className="aa-label">{t("form.visibility")}</span>
                    <div className="library-form__visibility">
                        <button
                            type="button"
                            className={`library-form__visibility-option ${!formData.public ? 'is-selected' : ''}`}
                            onClick={() => updateField('public', false)}
                            aria-pressed={!formData.public}>
                            <i className="bi bi-lock-fill"></i>
                            {t("form.private")}
                        </button>
                        <button
                            type="button"
                            className={`library-form__visibility-option ${formData.public ? 'is-selected' : ''}`}
                            onClick={() => updateField('public', true)}
                            aria-pressed={formData.public}>
                            <i className="bi bi-globe"></i>
                            {t("form.public")}
                        </button>
                    </div>
                    <p className="library-form__visibility-hint">
                        {formData.public ? t("form.publicHint") : t("form.privateHint")}
                    </p>
                </div>

                {submitError && <p className="library-form__error library-form__error--submit">{t("form.saveError")}</p>}

            </div>

            <div className="aa-modal__footer">
                <button
                    type="button"
                    className="aa-modal-btn aa-modal-btn--ghost"
                    onClick={onClose}>
                    {tCommon('actions.cancel')}
                </button>

                <button
                    type="submit"
                    className="aa-modal-btn aa-modal-btn--primary"
                    disabled={saving}>
                    {isEdit ? t("form.save") : t("form.create")}
                </button>
            </div>

        </form>
    </div>
    );
}