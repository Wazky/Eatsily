import { useState } from "react";
import { useTranslation } from "react-i18next";
import AccountFormModal from "./AccountFormModal";
import { accountErrorMessage } from "../utils/accountErrors";
import { setAppLanguage } from "../../../utils/i18n";

const LANGUAGE_OPTIONS = [null, 'es', 'en', 'gl'];

export default function PreferencesModal({ user, onSave, onClose }) {
    const { t } = useTranslation(["profile", "common"]);

    const [locale, setLocale] = useState(user.preferredLocale ?? null);
    const [error, setError] = useState(null);
    const [saving, setSaving] = useState(false);

    const handleSubmit = async () => {
        setSaving(true);
        setError(null);

        try {
            await onSave({ locale });
            if (locale) {
                setAppLanguage(locale);
            }
            onClose();
        } catch (err) {
            setError(err);
            setSaving(false);
        }
    };

    return (
    <AccountFormModal
        title={t("account.modals.preferences.title")}
        icon="bi-sliders"
        submitLabel={t("account.modals.save")}
        saving={saving}
        formError={error ? accountErrorMessage(t, error) : null}
        onSubmit={handleSubmit}
        onClose={onClose}>

        <fieldset className="account-form__field">
            <legend className="aa-label">{t("account.preferences.language")}</legend>

            <div className="account-form__choices">
                {LANGUAGE_OPTIONS.map(option => (
                    <label
                        key={option ?? 'none'}
                        className={`account-form__choice ${locale === option ? 'is-selected' : ''}`}>
                        <input
                            type="radio"
                            name="account-locale"
                            checked={locale === option}
                            onChange={() => { setLocale(option); setError(null); }}
                        />
                        {option ? t(`common:lang.${option}`) : t("account.preferences.noLanguage")}
                    </label>
                ))}
            </div>

            <p className="account-form__hint">{t("account.modals.preferences.hint")}</p>
        </fieldset>

    </AccountFormModal>
    );
}