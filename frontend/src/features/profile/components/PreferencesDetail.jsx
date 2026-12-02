import { useTranslation } from "react-i18next";

export default function PreferencesDetail({ user, onEdit }) {
    const { t } = useTranslation(["profile", "common"]);

    const language = user.preferredLocale
        ? t(`common:lang.${user.preferredLocale}`)
        : t("account.preferences.noLanguage");

    return (
    <section className="account-card shadow-sm">
        <header className="account-card__header">
            <h2 className="account-card__title">
                <i className="bi bi-sliders me-2"></i>
                {t("account.preferences.title")}
            </h2>
            <button type="button" className="btn aa-outline-primary aa-sm" onClick={onEdit}>
                {t("account.edit")}
            </button>
        </header>

        <dl className="account-card__rows">
            <dt>{t("account.preferences.language")}</dt>
            <dd>{language}</dd>
        </dl>
    </section>
    );
}