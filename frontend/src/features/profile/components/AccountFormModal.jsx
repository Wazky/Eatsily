import { useEffect } from "react";
import { useTranslation } from "react-i18next";

export default function AccountFormModal({
    title,
    icon,
    submitLabel,
    saving,
    formError,
    successMessage,
    danger = false,
    onSubmit,
    onClose,
    children
}) {
    const { t: tCommon } = useTranslation("common");

    useEffect(() => {
        const onKey = e => e.key === 'Escape' && onClose();
        document.addEventListener('keydown', onKey);

        return () => document.removeEventListener('keydown', onKey);
    }, [onClose]);

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit();
    };

    return (
    <div className="aa-modal-overlay" onClick={onClose}>
        <form
            className={`aa-modal ${danger ? 'aa-modal--danger' : 'aa-modal--primary'} account-form`}
            role="dialog"
            aria-modal="true"
            aria-labelledby="account-form-title"
            onClick={e => e.stopPropagation()}
            onSubmit={handleSubmit}
            noValidate>

            <button
                type="button"
                className="aa-modal__close"
                onClick={onClose}
                aria-label={tCommon('actions.close')}>
                <i className="bi bi-x-lg"></i>
            </button>

            <h3 id="account-form-title" className="aa-modal__title account-form__title">
                <i className={`bi ${icon} me-2`}></i>
                {title}
            </h3>

            <div className="account-form__body">
                {successMessage ? (
                    <p className="account-form__success">
                        <i className="bi bi-check-circle-fill"></i>
                        {successMessage}
                    </p>
                ) : (
                    <>
                        {children}

                        {formError && <p className="account-form__error account-form__error--submit">{formError}</p>}
                    </>
                )}
            </div>

            <div className="aa-modal__footer">
                {successMessage ? (
                    <button
                        type="button"
                        className="aa-modal-btn aa-modal-btn--primary"
                        onClick={onClose}
                        autoFocus>
                        {tCommon('actions.close')}
                    </button>
                ) : (
                    <>
                        <button
                            type="button"
                            className="aa-modal-btn aa-modal-btn--ghost"
                            onClick={onClose}>
                            {tCommon('actions.cancel')}
                        </button>

                        <button
                            type="submit"
                            className={`aa-modal-btn ${danger ? 'aa-modal-btn--danger' : 'aa-modal-btn--primary'}`}
                            disabled={saving}>
                            {submitLabel}
                        </button>
                    </>
                )}
            </div>

        </form>
    </div>
    );
}

export function AccountField({ id, label, error, hint, children }) {
    return (
    <div className="account-form__field">
        <label className="aa-label" htmlFor={id}>{label}</label>
        {children}
        {error && <p className="account-form__error">{error}</p>}
        {!error && hint && <p className="account-form__hint">{hint}</p>}
    </div>
    );
}