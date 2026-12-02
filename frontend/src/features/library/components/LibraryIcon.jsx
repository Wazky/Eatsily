import { LIBRARY_ICONS, LIBRARY_COLORS, DEFAULT_LIBRARY_ICON, DEFAULT_LIBRARY_COLOR } from "../constants";

export default function LibraryIcon({ icon, color, size = "md" }) {
    const iconClass = LIBRARY_ICONS[icon] ?? LIBRARY_ICONS[DEFAULT_LIBRARY_ICON];
    const background = LIBRARY_COLORS[color] ?? LIBRARY_COLORS[DEFAULT_LIBRARY_COLOR];

    return (
    <div className={`library-icon library-icon--${size}`} style={{ background }}>
        <i className={`bi ${iconClass}`}></i>
    </div>
    );
}