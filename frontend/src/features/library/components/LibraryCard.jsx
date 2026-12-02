import { useTranslation } from "react-i18next";
import KebabMenu from "../../../shared/components/KebabMenu";
import LibraryIcon from "./LibraryIcon";

export default function LibraryCard({ library, onCardClick, actions = [] }) {
    const { t } = useTranslation("library");

    return (
    <div
        className="library-card shadow-sm"
        onClick={onCardClick}
        role={onCardClick ? "button" : undefined}
    >

        <LibraryIcon icon={library.icon} color={library.color} />

        <div className="library-card__body">

            <h3 className="library-card__name">{library.name}</h3>
            {library.description && <p className="library-card__description">{library.description}</p>}

            <div className="library-card__meta">
                <span>{t("card.recipes", { count: library.recipeCount })}</span>
                {!library.public && (
                    <span className="library-card__private" title={t("card.private")}>
                        <i className="bi bi-lock-fill"></i>
                    </span>
                )}
            </div>

        </div>

        <div className="library-card__menu" onClick={e => e.stopPropagation()}>
            <KebabMenu actions={actions} />
        </div>

    </div>
    );
}