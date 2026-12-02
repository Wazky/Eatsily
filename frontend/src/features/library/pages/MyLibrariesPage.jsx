import { useState } from "react";
import { useTranslation } from "react-i18next";
import useMyLibraries from "../hooks/useMyLibraries";
import LibraryGrid from "../components/LibraryGrid";
import LibraryFormModal from "../components/LibraryFormModal";
import ConfirmModal from "../../../shared/components/ConfirmModal";

export default function MyLibrariesPage() {
    const { t } = useTranslation("library");
    const {
        libraries,
        loading,
        error,
        createLibrary,
        updateLibrary,
        deleteLibrary,
        toggleLibraryVisibility
    } = useMyLibraries();

    const [formOpen, setFormOpen] = useState(false);
    const [libraryToEdit, setLibraryToEdit] = useState(null);
    const [libraryToDelete, setLibraryToDelete] = useState(null);

    const openCreateForm = () => {
        setLibraryToEdit(null);
        setFormOpen(true);
    };

    const openEditForm = (library) => {
        setLibraryToEdit(library);
        setFormOpen(true);
    };

    const handleSubmit = async (libraryData) => {
        if (libraryToEdit) {
            await updateLibrary(libraryToEdit.id, libraryData);
        } else {
            await createLibrary(libraryData);
        }
        setFormOpen(false);
    };

    const confirmDelete = async () => {
        const libraryId = libraryToDelete;
        setLibraryToDelete(null);
        await deleteLibrary(libraryId);
    };

    const getActions = (library) => [
        {
            label: t("actions.edit"),
            icon: "bi bi-pencil",
            onClick: () => openEditForm(library)
        },
        {
            label: library.public ? t("actions.makePrivate") : t("actions.makePublic"),
            icon: library.public ? "bi bi-lock" : "bi bi-globe",
            onClick: () => toggleLibraryVisibility(library)
        },
        {
            label: t("actions.delete"),
            icon: "bi bi-trash",
            danger: true,
            onClick: () => setLibraryToDelete(library.id)
        }
    ];

    return (
    <div className="page-container">

        {libraries.length > 0 && (
        <div className="page-header">

            <p className="page-title">
                {t("myLibraries.count", { count: libraries.length })}
            </p>

            <button className="btn aa-primary aa-lg" onClick={openCreateForm}>
                {t("myLibraries.create")}
            </button>
        </div>
        )}

        { error && <p className="error-text">{error}</p>}

        { loading
            ? <p className="loading-text">{t("myLibraries.loading")}</p>
            : <LibraryGrid
                libraries={libraries}
                getActions={getActions}
                onCreate={openCreateForm}
            />
        }

        {formOpen && (
            <LibraryFormModal
                library={libraryToEdit}
                onSubmit={handleSubmit}
                onClose={() => setFormOpen(false)}
            />
        )}

        <ConfirmModal
            open={libraryToDelete !== null}
            icon="bi-trash"
            variant="danger"
            title={t("confirmations.deleteLibrary.title")}
            message={t("confirmations.deleteLibrary.message")}
            confirmLabel={t("confirmations.deleteLibrary.confirmLabel")}
            onConfirm={confirmDelete}
            onCancel={() => setLibraryToDelete(null)}
        />

    </div>
    );
}