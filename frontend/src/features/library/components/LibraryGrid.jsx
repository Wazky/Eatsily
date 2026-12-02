import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import LibraryCard from "./LibraryCard";
import LibraryEmptyState from "./LibraryEmptyState";

export default function LibraryGrid({ libraries, getActions, onCreate }) {
    const { t } = useTranslation("library");
    const navigate = useNavigate();

    if (!libraries || libraries.length === 0) {
        return (
            <LibraryEmptyState
                title={t("grid.empty.title")}
                subtitle={t("grid.empty.subtitle")}
                actionLabel={t("grid.empty.action")}
                onAction={onCreate}
            />
        );
    }

    return (
    <div className="library-grid">
        {libraries.map(library => (
            <LibraryCard
                key={library.id}
                library={library}
                onCardClick={() => navigate(ROUTES.LIBRARY_DETAIL.replace(':id', library.id))}
                actions={getActions ? getActions(library) : []}
            />
        ))}
    </div>
    );
}