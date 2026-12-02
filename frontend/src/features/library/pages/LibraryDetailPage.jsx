import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useNavigate, useParams } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import useAuthContext from "../../auth/context/AuthContext";
import useLibrary from "../hooks/useLibrary";
import LibraryIcon from "../components/LibraryIcon";
import LibraryEmptyState from "../components/LibraryEmptyState";
import LibraryFormModal from "../components/LibraryFormModal";
import RecipeGrid from "../../recipes/components/list/RecipeGrid";
import KebabMenu from "../../../shared/components/KebabMenu";
import ConfirmModal from "../../../shared/components/ConfirmModal";

export default function LibraryDetailPage() {
    const { id } = useParams();
    const { t } = useTranslation("library");
    const navigate = useNavigate();
    const { user } = useAuthContext();
    const {
        library,
        error,
        notFound,
        updateLibrary,
        toggleLibraryVisibility,
        deleteLibrary,
        removeRecipe
    } = useLibrary(id);

    const [formOpen, setFormOpen] = useState(false);
    const [confirmDeleteOpen, setConfirmDeleteOpen] = useState(false);

    if (notFound) {
        return (
        <div className="page-container">
            <LibraryEmptyState
                icon="bi-question-circle"
                title={t("detail.notFound.title")}
                subtitle={t("detail.notFound.subtitle")}
                actionLabel={t("detail.notFound.action")}
                onAction={() => navigate(ROUTES.LIBRARIES)}
            />
        </div>
        );
    }

    if (!library) {
        return (
        <div className="page-container">
            { error
                ? <p className="error-text">{error}</p>
                : <p className="loading-text">{t("detail.loading")}</p>
            }
        </div>
        );
    }

    const isOwner = library.ownerUsername === user?.username;
    const ownerProfilePath = ROUTES.USER.replace(':username', library.ownerUsername);

    const handleSubmit = async (libraryData) => {
        await updateLibrary(libraryData);
        setFormOpen(false);
    };

    const confirmDelete = async () => {
        setConfirmDeleteOpen(false);
        if (await deleteLibrary()) {
            navigate(ROUTES.LIBRARIES);
        }
    };

    const headerActions = [
        {
            label: t("actions.edit"),
            icon: "bi bi-pencil",
            onClick: () => setFormOpen(true)
        },
        {
            label: library.public ? t("actions.makePrivate") : t("actions.makePublic"),
            icon: library.public ? "bi bi-lock" : "bi bi-globe",
            onClick: toggleLibraryVisibility
        },
        {
            label: t("actions.delete"),
            icon: "bi bi-trash",
            danger: true,
            onClick: () => setConfirmDeleteOpen(true)
        }
    ];

    const getRecipeActions = (recipe) => [
        {
            label: t("actions.removeRecipe"),
            icon: "bi bi-bookmark-x",
            danger: true,
            onClick: () => removeRecipe(recipe.id)
        }
    ];

    return (
    <div className="page-container">

        <Link className="library-detail__back" to={isOwner ? ROUTES.LIBRARIES : ownerProfilePath}>
            <i className="bi bi-arrow-left"></i>
            {isOwner ? t("detail.backToMine") : t("detail.backToProfile", { username: library.ownerUsername })}
        </Link>

        <section className="library-detail__header shadow-sm">

            <LibraryIcon icon={library.icon} color={library.color} size="lg" />

            <div className="library-detail__info">
                <h2 className="library-detail__name">{library.name}</h2>
                {library.description && <p className="library-detail__description">{library.description}</p>}

                <div className="library-detail__meta">
                    <Link to={ownerProfilePath}>{t("detail.by", { username: library.ownerUsername })}</Link>
                    <span>{t("card.recipes", { count: library.recipeCount })}</span>
                    <span>
                        <i className={`bi ${library.public ? 'bi-globe' : 'bi-lock-fill'} me-1`}></i>
                        {library.public ? t("form.public") : t("form.private")}
                    </span>
                </div>
            </div>

            {isOwner && (
                <div className="library-detail__menu">
                    <KebabMenu actions={headerActions} />
                </div>
            )}

        </section>

        { error && <p className="error-text">{error}</p>}

        { library.recipes.length === 0
            ? <LibraryEmptyState
                icon="bi-journal-bookmark"
                title={t("detail.empty.title")}
                subtitle={isOwner ? t("detail.empty.ownerSubtitle") : t("detail.empty.subtitle")}
            />
            : <RecipeGrid
                recipes={library.recipes}
                getActions={isOwner ? getRecipeActions : undefined}
            />
        }

        {formOpen && (
            <LibraryFormModal
                library={library}
                onSubmit={handleSubmit}
                onClose={() => setFormOpen(false)}
            />
        )}

        <ConfirmModal
            open={confirmDeleteOpen}
            icon="bi-trash"
            variant="danger"
            title={t("confirmations.deleteLibrary.title")}
            message={t("confirmations.deleteLibrary.message")}
            confirmLabel={t("confirmations.deleteLibrary.confirmLabel")}
            onConfirm={confirmDelete}
            onCancel={() => setConfirmDeleteOpen(false)}
        />

    </div>
    );
}