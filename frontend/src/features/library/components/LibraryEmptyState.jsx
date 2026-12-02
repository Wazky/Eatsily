export default function LibraryEmptyState({ icon = "bi-collection", title, subtitle, actionLabel, onAction }) {
    return (
    <div className="library-grid__empty">

        <div className="library-grid__empty-icon">
            <i className={`bi ${icon}`}></i>
        </div>

        <p className="library-grid__empty-title">{title}</p>
        {subtitle && <p className="library-grid__empty-sub">{subtitle}</p>}

        {onAction && (
            <button className="btn aa-primary aa-lg mt-2" onClick={onAction}>
                {actionLabel}
            </button>
        )}
    </div>
    );
}