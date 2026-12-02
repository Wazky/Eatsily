import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import useMyLibraries from "../hooks/useMyLibraries";
import LibraryIcon from "./LibraryIcon";
import LibraryFormModal from "./LibraryFormModal";

export default function SaveToLibraryModal({ recipeId, onClose }) {
    const { t } = useTranslation("library");
    const { t: tCommon } = useTranslation("common");
    const { libraries, loading, error, createLibrary, toggleRecipe } = useMyLibraries(recipeId);

    const [pendingId, setPendingId] = useState(null);
    const [toggleError, setToggleError] = useState(false);
    const [formOpen, setFormOpen] = useState(false);

    useEffect(() => {
        if (formOpen) return;

        const onKey = e => e.key === 'Escape' && onClose();
        document.addEventListener('keydown', onKey);

        return () => document.removeEventListener('keydown', onKey);
    }, [formOpen, onClose]);

    const handleToggle = async (library) => {
        setPendingId(library.id);
        setToggleError(false);

        try {
            await toggleRecipe(library);
        } catch {
            setToggleError(true);
        } finally {
            setPendingId(null);
        }
    };

    const handleCreate = async (libraryData) => {
        const created = await createLibrary(libraryData);
        setFormOpen(false);
        await handleToggle(created);
    };

    return (
    <>
        <div className="aa-modal-overlay" onClick={onClose}>
            <div
                className="aa-modal aa-modal--primary save-to-library"
                role="dialog"
                aria-modal="true"
                aria-labelledby="save-to-library-title"
                onClick={e => e.stopPropagation()}>

                <button
                    type="button"
                    className="aa-modal__close"
                    onClick={onClose}
                    aria-label={tCommon('actions.close')}>
                    <i className="bi bi-x-lg"></i>
                </button>

                <div className="aa-modal__icon aa-modal__icon--primary">
                    <i className="bi bi-bookmark-plus"></i>
                </div>

                <div className="aa-modal__header">
                    <h3 id="save-to-library-title" className="aa-modal__title">{t("save.title")}</h3>
                </div>

                <div className="save-to-library__body">

                    {loading && <p className="save-to-library__message">{t("save.loading")}</p>}
                    {error && <p className="save-to-library__message">{error}</p>}
                    {!loading && !error && libraries.length === 0 && (
                        <p className="save-to-library__message">{t("save.empty")}</p>
                    )}

                    <ul className="save-to-library__list">
                        {libraries.map(library => (
                            <li key={library.id}>
                                <label className={`save-to-library__item ${pendingId === library.id ? 'is-pending' : ''}`}>
                                    <LibraryIcon icon={library.icon} color={library.color} size="sm" />

                                    <span className="save-to-library__info">
                                        <span className="save-to-library__name">{library.name}</span>
                                        <span className="save-to-library__count">
                                            {t("card.recipes", { count: library.recipeCount })}
                                            {!library.public && <i className="bi bi-lock-fill ms-2"></i>}
                                        </span>
                                    </span>

                                    <input
                                        type="checkbox"
                                        className="visually-hidden save-to-library__check"
                                        checked={!!library.containsRecipe}
                                        disabled={pendingId !== null}
                                        onChange={() => handleToggle(library)}
                                    />
                                    <i className={`bi ${library.containsRecipe ? 'bi-bookmark-fill' : 'bi-bookmark'} save-to-library__mark`} aria-hidden="true"></i>
                                </label>
                            </li>
                        ))}
                    </ul>

                    {toggleError && <p className="library-form__error library-form__error--submit">{t("save.error")}</p>}

                    <button
                        type="button"
                        className="save-to-library__new"
                        onClick={() => setFormOpen(true)}>
                        <i className="bi bi-plus-lg"></i>
                        {t("save.newLibrary")}
                    </button>

                </div>

                <div className="aa-modal__footer">
                    <button
                        type="button"
                        className="aa-modal-btn aa-modal-btn--primary"
                        onClick={onClose}>
                        {t("save.done")}
                    </button>
                </div>

            </div>
        </div>

        {formOpen && (
            <LibraryFormModal
                onSubmit={handleCreate}
                onClose={() => setFormOpen(false)}
            />
        )}
    </>
    );
}