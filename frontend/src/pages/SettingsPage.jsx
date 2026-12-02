import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { ROUTES } from "../constants/routes";
import { useAuthContext } from "../features/auth/context/AuthContext";
import useUser from "../features/profile/hooks/useUser";
import AccountInfoDetail from "../features/profile/components/AccountInfoDetail";
import PersonalInfoDetail from "../features/profile/components/PersonalInfoDetail";
import SecurityDetail from "../features/profile/components/SecurityDetail";
import PreferencesDetail from "../features/profile/components/PreferencesDetail";
import DangerZone from "../features/profile/components/DangerZone";
import PersonalDataModal from "../features/profile/components/PersonalDataModal";
import EmailModal from "../features/profile/components/EmailModal";
import PasswordModal from "../features/profile/components/PasswordModal";
import PreferencesModal from "../features/profile/components/PreferencesModal";
import DeleteAccountModal from "../features/profile/components/DeleteAccountModal";

export default function SettingsPage() {
    const { t } = useTranslation("profile");
    const { user, loading, error, updatePersonalData, updateEmail, changePassword, updatePreferences, deleteAccount } = useUser();
    const { clearSession } = useAuthContext();
    const navigate = useNavigate();
    const [openModal, setOpenModal] = useState(null);
    const closeModal = () => setOpenModal(null);

    const handleDeleteAccount = async (data) => {
        await deleteAccount(data);
        navigate(ROUTES.LOGIN, { replace: true, flushSync: true });
        clearSession();
    };

    return (
    <div className="page-container">

        { loading && <p className="loading-text">{t("account.loading")}</p> }

        { error && <p className="error-text">{t("account.error")}</p> }

        { user && (
            <div className="account-details">
                <AccountInfoDetail user={user} onChangeEmail={() => setOpenModal('email')} />
                <PersonalInfoDetail user={user} onEdit={() => setOpenModal('personal')} />
                <SecurityDetail onChangePassword={() => setOpenModal('password')} />
                <PreferencesDetail user={user} onEdit={() => setOpenModal('preferences')} />
                <DangerZone onDelete={() => setOpenModal('delete')} />
            </div>
        )}

        { user && openModal === 'personal' && (
            <PersonalDataModal user={user} onSave={updatePersonalData} onClose={closeModal} />
        )}

        { user && openModal === 'email' && (
            <EmailModal user={user} onSave={updateEmail} onClose={closeModal} />
        )}

        { user && openModal === 'password' && (
            <PasswordModal onSave={changePassword} onClose={closeModal} />
        )}

        { user && openModal === 'preferences' && (
            <PreferencesModal user={user} onSave={updatePreferences} onClose={closeModal} />
        )}

        { user && openModal === 'delete' && (
            <DeleteAccountModal user={user} onDelete={handleDeleteAccount} onClose={closeModal} />
        )}

    </div>
    );
}