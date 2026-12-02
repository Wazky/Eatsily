import { useState } from "react";
import { useTranslation } from "react-i18next";
import AccountFormModal, { AccountField } from "./AccountFormModal";
import { splitAccountError } from "../utils/accountErrors";

const EMAIL_MAX_LENGTH = 100;

export default function EmailModal({ user, onSave, onClose }) {
    const { t } = useTranslation("profile");

    const [email, setEmail] = useState(user.email ?? '');
    const [currentPassword, setCurrentPassword] = useState('');
    const [error, setError] = useState(null);
    const [saving, setSaving] = useState(false);

    const { fieldErrors, formError } = splitAccountError(t, error, ['email', 'currentPassword']);

    const handleSubmit = async () => {
        setSaving(true);
        setError(null);

        try {
            await onSave({ email, currentPassword });
            onClose();
        } catch (err) {
            setError(err);
            setSaving(false);
        }
    };

    return (
    <AccountFormModal
        title={t("account.modals.email.title")}
        icon="bi-envelope"
        submitLabel={t("account.modals.save")}
        saving={saving}
        formError={formError}
        onSubmit={handleSubmit}
        onClose={onClose}>

        <AccountField id="account-email" label={t("account.modals.email.newEmail")} error={fieldErrors.email}>
            <input
                id="account-email"
                type="email"
                className={`form-control aa-input ${fieldErrors.email ? 'is-invalid' : ''}`}
                maxLength={EMAIL_MAX_LENGTH}
                autoComplete="email"
                value={email}
                onChange={e => { setEmail(e.target.value); setError(null); }}
                autoFocus
            />
        </AccountField>

        <AccountField
            id="account-email-password"
            label={t("account.modals.currentPassword")}
            error={fieldErrors.currentPassword}
            hint={t("account.modals.email.passwordHint")}>
            <input
                id="account-email-password"
                type="password"
                className={`form-control aa-input ${fieldErrors.currentPassword ? 'is-invalid' : ''}`}
                autoComplete="current-password"
                value={currentPassword}
                onChange={e => { setCurrentPassword(e.target.value); setError(null); }}
            />
        </AccountField>

    </AccountFormModal>
    );
}