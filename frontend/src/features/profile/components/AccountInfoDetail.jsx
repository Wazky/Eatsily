import { useTranslation } from "react-i18next";
import { formatDate } from "../../../utils/helpers";

export default function AccountInfoDetail({ user, onChangeEmail }) {
    const { t } = useTranslation("profile");
    const notAvailable = t("account.notAvailable");

    return (
    <section className="account-card shadow-sm">
        <header className="account-card__header">
            <h2 className="account-card__title">
                <i className="bi bi-person-circle me-2"></i>
                {t("account.info.title")}
            </h2>
            <button type="button" className="btn aa-outline-primary aa-sm" onClick={onChangeEmail}>
                {t("account.info.changeEmail")}
            </button>
        </header>

        <dl className="account-card__rows">
            <dt>{t("account.info.username")}</dt>
            <dd>{user.username || notAvailable}</dd>

            <dt>{t("account.info.email")}</dt>
            <dd>{user.email || notAvailable}</dd>

            <dt>{t("account.info.created")}</dt>
            <dd>{user.creationDate ? formatDate(user.creationDate) : notAvailable}</dd>
        </dl>
    </section>
    );
}