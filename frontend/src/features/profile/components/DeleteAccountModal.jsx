import { useState } from "react";
import { useTranslation } from "react-i18next";
import AccountFormModal, { AccountField } from "./AccountFormModal";
import { splitAccountError } from "../utils/accountErrors";

export default function DeleteAccountModal({ user, onDelete, onClose }) {
    const { t } = useTranslation("profile");

    const [username, setUsername] = useState('');
    const [currentPassword, setCurrentPassword] = useState('');
    const [error, setError] = useState(null);
    const [usernameMismatch, setUsernameMismatch] = useState(false);
    const [deleting, setDeleting] = useState(false);

    const { fieldErrors, formError } = splitAccountError(t, error, ['currentPassword']);
    const usernameError = usernameMismatch ? t("account.modals.delete.usernameMismatch") : null;

    const clearErrors = () => {
        setError(null);
        setUsernameMismatch(false);
    };

    const handleSubmit = async () => {
        clearErrors();

        if (username.trim() !== user.username) {
            setUsernameMismatch(true);
            return;
        }

        setDeleting(true);

        try {
            await onDelete({ currentPassword });
        } catch (err) {
            setError(err);
            setDeleting(false);
        }
    };

    return (
    <AccountFormModal
        title={t("account.modals.delete.title")}
        icon="bi-exclamation-triangle"
        submitLabel={t("account.danger.deleteButton")}
        saving={deleting}
        formError={formError}
        danger
        onSubmit={handleSubmit}
        onClose={onClose}>

        <p className="account-form__warning">{t("account.modals.delete.warning")}</p>

        <AccountField
            id="account-delete-username"
            label={<>{t("account.modals.delete.usernameLabel")} <span className="account-form__literal">{user.username}</span></>}
            error={usernameError}>
            <input
                id="account-delete-username"
                type="text"
                className={`form-control aa-input ${usernameError ? 'is-invalid' : ''}`}
                autoComplete="off"
                value={username}
                onChange={e => { setUsername(e.target.value); clearErrors(); }}
                autoFocus
            />
        </AccountField>

        <AccountField id="account-delete-password" label={t("account.modals.currentPassword")} error={fieldErrors.currentPassword}>
            <input
                id="account-delete-password"
                type="password"
                className={`form-control aa-input ${fieldErrors.currentPassword ? 'is-invalid' : ''}`}
                autoComplete="current-password"
                value={currentPassword}
                onChange={e => { setCurrentPassword(e.target.value); clearErrors(); }}
            />
        </AccountField>

    </AccountFormModal>
    );
}