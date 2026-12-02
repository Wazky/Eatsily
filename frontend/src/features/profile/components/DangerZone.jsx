import { useTranslation } from "react-i18next";

export default function DangerZone({ onDelete }) {
    const { t } = useTranslation("profile");

    return (
    <section className="account-card account-card--danger shadow-sm">
        <h2 className="account-card__title">
            <i className="bi bi-exclamation-triangle me-2"></i>
            {t("account.danger.title")}
        </h2>

        <div className="account-danger__row">
            <div>
                <p className="account-danger__heading">{t("account.danger.deleteTitle")}</p>
                <p className="account-danger__text">{t("account.danger.deleteText")}</p>
            </div>
            <button type="button" className="btn aa-danger aa-sm" onClick={onDelete}>
                {t("account.danger.deleteButton")}
            </button>
        </div>
    </section>
    );
}