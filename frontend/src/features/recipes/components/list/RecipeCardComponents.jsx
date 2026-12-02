/* ==========================================================================
 * RECIPE CARD COMPONENTS
 * ========================================================================== */

import { useTranslation } from "react-i18next";

// ─── Image Section ────────────────────────────────────────────────────────

export function PlaceholderIcon() {
    return <i className="bi bi-image recipe-card__image-placeholder" />;
}

const DIFFICULTY_CLASSES = {
    EASY:   'badge--difficulty-easy',
    MEDIUM: 'badge--difficulty-medium',
    HARD:   'badge--difficulty-hard',
};

const DIFFICULTY_LABELS = {
    EASY:   'recipeLabels.difficulty.easy',
    MEDIUM: 'recipeLabels.difficulty.medium',
    HARD:   'recipeLabels.difficulty.hard',
};

export function DifficultyBadge({ difficulty }) {
    const { t } = useTranslation("recipes");
    const cls   = DIFFICULTY_CLASSES[difficulty] ?? 'badge--difficulty-easy';
    const label = DIFFICULTY_LABELS[difficulty]  ?? difficulty;

    return (
        <span className={`badge ${cls}`} >
            {t(label)}
        </span>
    );
}

export function LunchBoxBadge() {
    const { t } = useTranslation("recipes");

    return (
    <span className="badge badge-lunchbox">
        {t("recipeLabels.lunchbox")}
    </span>        
    );
}

export function PrivateIndicator() {
    const { t } = useTranslation("recipes");
    const label = t("recipeList.recipeGrid.recipeCard.privacy.private");

    return (
    <span className="recipe-card__private-indicator">
        <i className="bi bi-lock-fill" aria-hidden="true"></i>
        <span className="recipe-card__private-tooltip">{label}</span>
    </span>
    );
}

// ─── Body Section ────────────────────────────────────────────────────────

export function ClockIcon() {
    return <i className="bi bi-clock meta-icon" />;
}

export function ActiveTimeIcon() {
    return <i className="bi bi-lightning-charge-fill meta-icon" />;
}

export function TotalTimeIcon() {
    return <i className="bi bi-clock-history meta-icon" />;
}

export function ServingsIcon() {
    return <i className="bi bi-people meta-icon" />;
}

export function IngredientsIcon() {
    return <i className="bi bi-basket meta-icon" />;
}

export function StepsIcon() {
    return <i className="bi bi-list-ol meta-icon" />;
}

// ─── Footer Section ────────────────────────────────────────────────────────  

export function LockIcon() {
    return <i className="bi bi-lock-fill meta-icon" />;
}

export function UnlockIcon() {
    return <i className="bi bi-unlock meta-icon" />;
}


