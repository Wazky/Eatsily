import { useTranslation } from "react-i18next";
import { Link, useParams } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import useAuthContext from "../../auth/context/AuthContext";
import useUserLibraries from "../../library/hooks/useUserLibraries";
import LibraryGrid from "../../library/components/LibraryGrid";
import LibraryEmptyState from "../../library/components/LibraryEmptyState";

export default function UserProfilePage() {
    const { username } = useParams();
    const { t } = useTranslation("profile");
    const { user } = useAuthContext();
    const { libraries, loading, error, notFound } = useUserLibraries(username);

    const isMe = user?.username === username;

    if (notFound) {
        return (
        <div className="page-container">
            <LibraryEmptyState
                icon="bi-person-x"
                title={t("userProfile.notFound.title")}
                subtitle={t("userProfile.notFound.subtitle", { username })}
            />
        </div>
        );
    }

    return (
    <div className="page-container">

        <section className="user-profile__header shadow-sm">
            <div className="user-profile__avatar">{username.slice(0, 2).toUpperCase()}</div>
            <h2 className="user-profile__username">@{username}</h2>
            {isMe && (
                <Link className="btn aa-primary user-profile__settings" to={ROUTES.SETTINGS}>
                    <i className="bi bi-gear me-2"></i>
                    {t("userProfile.accountSettings")}
                </Link>
            )}
        </section>

        {isMe && (
            <p className="user-profile__own-hint">
                <i className="bi bi-info-circle me-2"></i>
                {t("userProfile.ownHint")}{" "}
                <Link to={ROUTES.LIBRARIES}>{t("userProfile.ownHintLink")}</Link>
            </p>
        )}

        {libraries.length > 0 && (
            <p className="page-title">
                {t("userProfile.publicLibraries", { count: libraries.length })}
            </p>
        )}

        { error && <p className="error-text">{error}</p>}

        { loading
            ? <p className="loading-text">{t("userProfile.loading")}</p>
            : libraries.length === 0
                ? <LibraryEmptyState
                    title={t("userProfile.empty.title")}
                    subtitle={t("userProfile.empty.subtitle", { username })}
                />
                : <LibraryGrid libraries={libraries} />
        }

    </div>
    );
}