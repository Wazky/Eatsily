import { useTranslation } from "react-i18next";

export default function SecurityDetail({ onChangePassword }) {
    const { t } = useTranslation("profile");

    return (
    <section className="account-card shadow-sm">
        <header className="account-card__header">
            <h2 className="account-card__title">
                <i className="bi bi-shield-lock me-2"></i>
                {t("account.security.title")}
            </h2>
            <button type="button" className="btn aa-outline-primary aa-sm" onClick={onChangePassword}>
                {t("account.security.changePassword")}
            </button>
        </header>

        <dl className="account-card__rows">
            <dt>{t("account.security.password")}</dt>
            <dd>••••••••</dd>
        </dl>
    </section>
    );
}