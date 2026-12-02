import { useState } from "react";
import { useTranslation } from "react-i18next";
import AccountFormModal, { AccountField } from "./AccountFormModal";
import { splitAccountError } from "../utils/accountErrors";

const NAME_MAX_LENGTH = 50;
const SURNAME_MAX_LENGTH = 100;

export default function PersonalDataModal({ user, onSave, onClose }) {
    const { t } = useTranslation("profile");

    const [name, setName] = useState(user.name ?? '');
    const [surname, setSurname] = useState(user.surname ?? '');
    const [error, setError] = useState(null);
    const [saving, setSaving] = useState(false);

    const { fieldErrors, formError } = splitAccountError(t, error, ['name', 'surname']);

    const handleSubmit = async () => {
        setSaving(true);
        setError(null);

        try {
            await onSave({ name, surname });
            onClose();
        } catch (err) {
            setError(err);
            setSaving(false);
        }
    };

    return (
    <AccountFormModal
        title={t("account.modals.personal.title")}
        icon="bi-person-vcard"
        submitLabel={t("account.modals.save")}
        saving={saving}
        formError={formError}
        onSubmit={handleSubmit}
        onClose={onClose}>

        <AccountField id="account-name" label={t("account.personal.name")} error={fieldErrors.name}>
            <input
                id="account-name"
                type="text"
                className={`form-control aa-input ${fieldErrors.name ? 'is-invalid' : ''}`}
                maxLength={NAME_MAX_LENGTH}
                autoComplete="given-name"
                value={name}
                onChange={e => { setName(e.target.value); setError(null); }}
                autoFocus
            />
        </AccountField>

        <AccountField id="account-surname" label={t("account.personal.surname")} error={fieldErrors.surname}>
            <input
                id="account-surname"
                type="text"
                className={`form-control aa-input ${fieldErrors.surname ? 'is-invalid' : ''}`}
                maxLength={SURNAME_MAX_LENGTH}
                autoComplete="family-name"
                value={surname}
                onChange={e => { setSurname(e.target.value); setError(null); }}
            />
        </AccountField>

    </AccountFormModal>
    );
}