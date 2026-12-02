import { useEffect } from "react";
import { useTranslation } from "react-i18next";

export default function ConfirmModal({
    open,
    icon,
    title,
    message,
    confirmLabel,
    cancelLabel,
    variant = 'danger',
    onConfirm,
    onCancel
}) {
    const { t } = useTranslation("common");

    useEffect(() => {
        if (!open) return;

        const onKey = e => e.key === 'Escape' && onCancel?.();
        document.addEventListener('keydown', onKey);

        return () => document.removeEventListener('keydown', onKey);
    }, [open, onCancel]);


    if (!open) return null;

    return (
        <div className="aa-modal-overlay" onClick={onCancel}>
            <div
                className={`aa-modal aa-modal--${variant}`}
                role="dialog"
                aria-modal="true"
                aria-labelledby="aa-modal-title"
                onClick={e => e.stopPropagation()}>

                <button
                    type="button"
                    className="aa-modal__close"
                    onClick={onCancel}
                    aria-label={t('actions.close')}>
                    <i className="bi bi-x-lg"></i>
                </button>

                {icon && (
                    <div className={`aa-modal__icon aa-modal__icon--${variant}`}>
                        <i className={`bi ${icon}`}></i>
                    </div>
                )}

                <div className="aa-modal__header">
                    <h3 id="aa-modal-title" className="aa-modal__title">{title}</h3>
                </div>

                <div className="aa-modal__body">
                    {typeof message === 'string' ? <p>{message}</p> : message}
                </div>

                <div className="aa-modal__footer">
                    <button
                        type="button"
                        className="aa-modal-btn aa-modal-btn--ghost"
                        onClick={onCancel}>
                        {cancelLabel ?? t('actions.cancel')}
                    </button>

                    <button
                        type="button"
                        className={`aa-modal-btn aa-modal-btn--${variant}`}
                        onClick={onConfirm}
                        autoFocus>
                        {confirmLabel ?? t('actions.confirm')}
                    </button>
                </div>

            </div>
        </div>
    );

}