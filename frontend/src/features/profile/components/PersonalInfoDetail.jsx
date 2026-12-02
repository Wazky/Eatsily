import { useTranslation } from "react-i18next";

export default function PersonalInfoDetail({ user, onEdit }) {
    const { t } = useTranslation("profile");
    const notAvailable = t("account.notAvailable");

    return (
    <section className="account-card shadow-sm">
        <header className="account-card__header">
            <h2 className="account-card__title">
                <i className="bi bi-person-vcard me-2"></i>
                {t("account.personal.title")}
            </h2>
            <button type="button" className="btn aa-outline-primary aa-sm" onClick={onEdit}>
                {t("account.edit")}
            </button>
        </header>

        <dl className="account-card__rows">
            <dt>{t("account.personal.name")}</dt>
            <dd>{user.name || notAvailable}</dd>

            <dt>{t("account.personal.surname")}</dt>
            <dd>{user.surname || notAvailable}</dd>
        </dl>
    </section>
    );
}