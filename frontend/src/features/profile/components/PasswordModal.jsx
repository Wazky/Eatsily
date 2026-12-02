import { useState } from "react";
import { useTranslation } from "react-i18next";
import AccountFormModal, { AccountField } from "./AccountFormModal";
import { splitAccountError } from "../utils/accountErrors";

export default function PasswordModal({ onSave, onClose }) {
    const { t } = useTranslation("profile");

    const [currentPassword, setCurrentPassword] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [error, setError] = useState(null);
    const [mismatch, setMismatch] = useState(false);
    const [saving, setSaving] = useState(false);
    const [saved, setSaved] = useState(false);

    const { fieldErrors, formError } = splitAccountError(t, error, ['currentPassword', 'newPassword']);
    const confirmError = mismatch ? t("account.modals.password.mismatch") : null;

    const clearErrors = () => {
        setError(null);
        setMismatch(false);
    };

    const handleSubmit = async () => {
        clearErrors();

        if (newPassword !== confirmPassword) {
            setMismatch(true);
            return;
        }

        setSaving(true);

        try {
            await onSave({ currentPassword, newPassword });
            setSaved(true);
        } catch (err) {
            setError(err);
        } finally {
            setSaving(false);
        }
    };

    return (
    <AccountFormModal
        title={t("account.modals.password.title")}
        icon="bi-shield-lock"
        submitLabel={t("account.modals.password.submit")}
        saving={saving}
        formError={formError}
        successMessage={saved ? t("account.modals.password.success") : null}
        onSubmit={handleSubmit}
        onClose={onClose}>

        <AccountField id="account-current-password" label={t("account.modals.currentPassword")} error={fieldErrors.currentPassword}>
            <input
                id="account-current-password"
                type="password"
                className={`form-control aa-input ${fieldErrors.currentPassword ? 'is-invalid' : ''}`}
                autoComplete="current-password"
                value={currentPassword}
                onChange={e => { setCurrentPassword(e.target.value); clearErrors(); }}
                autoFocus
            />
        </AccountField>

        <AccountField
            id="account-new-password"
            label={t("account.modals.password.newPassword")}
            error={fieldErrors.newPassword}
            hint={t("account.modals.password.rule")}>
            <input
                id="account-new-password"
                type="password"
                className={`form-control aa-input ${fieldErrors.newPassword ? 'is-invalid' : ''}`}
                autoComplete="new-password"
                value={newPassword}
                onChange={e => { setNewPassword(e.target.value); clearErrors(); }}
            />
        </AccountField>

        <AccountField id="account-confirm-password" label={t("account.modals.password.confirmPassword")} error={confirmError}>
            <input
                id="account-confirm-password"
                type="password"
                className={`form-control aa-input ${confirmError ? 'is-invalid' : ''}`}
                autoComplete="new-password"
                value={confirmPassword}
                onChange={e => { setConfirmPassword(e.target.value); clearErrors(); }}
            />
        </AccountField>

    </AccountFormModal>
    );
}