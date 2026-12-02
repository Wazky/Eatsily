import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { ROUTES } from "../../../constants/routes.js";
import useRecipeDetail from "../hooks/useRecipeDetail.jsx";
import { DifficultyBadge, LunchBoxBadge, PlaceholderIcon } from "../components/list/RecipeCardComponents";
import { upperFirst } from "../../../utils/helpers";
import useAuthContext from "../../auth/context/AuthContext";
import ConfirmModal from "../../../shared/components/ConfirmModal";
import MediaService from "../../../services/media/MediaService";
import AllergenIcons from "../../catalog/components/AllergenIcons";
import { SUPPORTED_LOCALES } from "../constants.js";
import RecipeLocaleSelect from "../components/common/RecipeLocaleSelect";
import SaveToLibraryModal from "../../library/components/SaveToLibraryModal";

export default function RecipeDetailPage() {
    const { t } = useTranslation("recipes");
    const { t: tLibrary } = useTranslation("library");
    const navigate = useNavigate();
    const location = useLocation();

    const { recipe, loading, error, locale, changeLocale, toggleRecipeVisibility, deleteRecipe } = useRecipeDetail();
    
    const { user } = useAuthContext();  
    const isAuthor = recipe?.authorUsername === user?.username;

    const [servings, setServings] = useState(null);
    const [confirmModal, setConfirmModal] = useState(null); // 'delete' | 'visibility' | null
    const [saveOpen, setSaveOpen] = useState(false);

    const baseServings = recipe?.servings ?? 1;
    const currentServings = servings ?? baseServings;

    const changeServings = (delta) => {
        const next = currentServings + delta;
        if (next >= 1) {
            setServings(next);
        }
    };

    if (loading) {
        return (
        <div className="page-container">
            <p className="loading-text">{t("recipeDetail.loading")}</p>
        </div>
        );
    }

    if (error || !recipe) {
        return (
        <div className="page-container">
            <p className="error-text">{t("recipeDetail.notFound")}</p>
        </div>
        );
    }

    const confirmToggleVisibility = async () => {
        setConfirmModal(null);
        try {
            await toggleRecipeVisibility(recipe.id, !recipe.public);
        } catch (err) {
            alert(t("recipeDetail.toggleVisibilityError"));
        }
    };

    const confirmDelete = async () => {
        setConfirmModal(null);
        try {
            await deleteRecipe(recipe.id);
            navigate(location.state?.from ?? ROUTES.MY_RECIPES, { replace: true });
        } catch (err) {
            alert(t("recipeDetail.deleteError"));
        }
    };

    const hasMultipleLocales = recipe.availableLocales?.length > 1;
    const missingLocales = SUPPORTED_LOCALES.filter(l => !recipe.availableLocales?.includes(l.value));
    const canAddLanguage = isAuthor && missingLocales.length > 0;

    const goToAddTranslation = (newLocale) => {
        navigate(`${ROUTES.RECIPE_ADD_TRANSLATION.replace(':id', recipe.id)}?locale=${newLocale}&ref=${locale}`);
    };

    return (
    <div className="page-container">
        <div className="recipe-detail">

            <div className="recipe-detail__header">

                {/* Recipe Image */}
                <div className="recipe-detail__image">
                    {recipe.imagePath
                        ? <img src={MediaService.getImageUrl(recipe.imagePath)} alt={recipe.translation.title} className="img-fluid" />
                        : <PlaceholderIcon/>
                    }

                    {/* Visibility band (top of the image) */}
                    <VisibilityBand
                        isPublic={recipe.public}
                        startAction={
                            /* Create a component for the back button (with logic) */
                            <button
                                type="button"
                                className="btn aa-ghost"
                                onClick={() => navigate(-1)}
                            >
                                <i className="bi bi-arrow-left me-2"/>
                                {t("recipeDetail.backButton")}
                            </button>
                        }
                        endAction={
                            <button
                                type="button"
                                className="btn aa-text recipe-detail__save"
                                onClick={() => setSaveOpen(true)}
                                aria-label={tLibrary("save.button")}
                                title={tLibrary("save.button")}
                            >
                                <i className="bi bi-bookmark-plus me-2"></i>
                                {tLibrary("save.buttonShort")}
                            </button>
                        }
                    />
                </div>

                <div className="recipe-detail__info-actions">

                    {/* Basic Recipe Information */}
                    <div className="recipe-detail__info">

                        {/* Title and Language Selector */}
                        <div className="recipe-detail__title-row">
                            <h1 className="recipe-detail__title">{recipe.translation.title}</h1>

                            {(hasMultipleLocales || canAddLanguage) && (
                                <RecipeLocaleSelect
                                    availableLocales={recipe.availableLocales}
                                    missingLocales={missingLocales}
                                    locale={locale}
                                    changeLocale={changeLocale}
                                    canAddLanguage={canAddLanguage}
                                    onAddLocale={goToAddTranslation}
                                />
                            )}
                        </div>

                        {recipe.translation.description
                            ?   <p className="recipe-detail__description">
                                    {recipe.translation.description}
                                </p>
                            :   <p className="recipe-detail__description recipe-detail__description--empty">
                                    {t("recipeDetail.noDescription")}
                                </p>
                        }

                        {/* Summary: badges + allergens (left) | time box (right) */}
                        <div className="recipe-detail__summary">

                            <div className="recipe-detail__summary-tags">

                                {/* Badges */}
                                <div className="recipe-detail__badges">

                                    {recipe.difficulty && (
                                        <DifficultyBadge difficulty={recipe.difficulty} />
                                    )}

                                    {recipe.lunchbox && (
                                        <LunchBoxBadge />
                                    )}

                                    {/* Base servings */}
                                    <span className="badge recipe-detail__servings-badge">
                                        <i className="bi bi-people-fill" />
                                        {t("recipeDetail.metadata.servingsValue", { count: baseServings })}
                                    </span>

                                </div>

                                {/* Allergens */}
                                {recipe.allergens?.length > 0 && (
                                    <div className="recipe-detail__allergens">
                                        <span className="recipe-detail__allergens-label">
                                            {t("allergenLabels.title")}
                                        </span>
                                        <AllergenIcons allergens={recipe.allergens} locale={locale} size="md" />
                                    </div>
                                )}
                            </div>

                            {/* Time Information: (prep + cook = active) | wait, then total underneath */}
                            <div className={`recipe-detail__time-box ${recipe.waitingTime > 0 ? '' : 'recipe-detail__time-box--no-wait'}`}>

                                {/* Active Time = Prep + Cook */}
                                <div className="recipe-detail__time-active">
                                    <TimeCell
                                        icon="bi-clock"
                                        label={t("recipeDetail.metadata.prepTime")}
                                        value={t("recipeDetail.metadata.timeValue", { time: recipe.preparationTime })}
                                    />

                                    {recipe.cookingTime > 0 && (
                                        <>
                                            <span className="recipe-detail__time-op">+</span>
                                            <TimeCell
                                                icon="bi-clock"
                                                label={t("recipeDetail.metadata.cookingTime")}
                                                value={t("recipeDetail.metadata.timeValue", { time: recipe.cookingTime })}
                                            />
                                        </>
                                    )}

                                    <TimeCell
                                        className="recipe-detail__time-cell--active"
                                        icon="bi-lightning-charge-fill"
                                        label={t("recipeDetail.metadata.effectiveTime")}
                                        value={t("recipeDetail.metadata.effectiveTimeValue", { time: recipe.activeTime })}
                                    />
                                </div>

                                {/* Waiting time, beside the active block */}
                                {recipe.waitingTime > 0 && (
                                    <div className="recipe-detail__time-wait">
                                        <TimeCell
                                            icon="bi-hourglass-split"
                                            label={t("recipeDetail.metadata.waitingTime")}
                                            value={t("recipeDetail.metadata.timeValue", { time: recipe.waitingTime })}
                                        />
                                    </div>
                                )}

                                {/* Total Time = Active + Wait */}
                                <div className="recipe-detail__time-total">
                                    <div className="recipe-detail__time-derived">
                                        <i className="bi bi-clock-history" />
                                        <span className="recipe-detail__time-derived-label">
                                            {t("recipeDetail.metadata.totalTime")}
                                        </span>
                                        <span className="recipe-detail__time-derived-value">
                                            {t("recipeDetail.metadata.totalTimeValue", { time: recipe.totalTime })}
                                        </span>
                                    </div>
                                </div>

                            </div>
                        </div>

                        {/* Author */}
                        <Link className="recipe-detail__author" to={ROUTES.USER.replace(":username", recipe.authorUsername)}>
                            <div className="author-avatar">
                                {recipe.authorUsername?.slice(0, 2).toUpperCase()}
                            </div>
                            <span>{recipe.authorUsername}</span>
                        </Link>

                    </div>

                    {/* Author Actions */}
                    {isAuthor && (                    
                        <div className="recipe-detail__actions">


                            {/* Toggle visibility */}
                            <button
                                type="button"
                                className={`btn ${recipe.public ? 'recipe-detail__make-private' : 'aa-accent'}`}
                                onClick={() => setConfirmModal('visibility')}
                            >
                                <i className={`bi ${recipe.public ? 'bi-lock' : 'bi-globe'}`} />
                                <span>
                                    {recipe.public
                                        ? t("recipeDetail.actions.makePrivate")
                                        : t("recipeDetail.actions.makePublic")
                                    }
                                </span>
                            </button>

                            {/* Edit recipe */}
                            <button
                                type="button"
                                className="btn aa-secondary aa-outline"
                                onClick={() => navigate(`${ROUTES.RECIPE_EDIT.replace(':id', recipe.id)}?locale=${locale}`)}
                            >
                                <i className="bi bi-pencil" />
                                <span>{t("recipeDetail.actions.edit")}</span>
                            </button>

                            {/* Delete recipe */}
                            <button
                                type="button"
                                className="btn aa-danger aa-outline"
                                onClick={() => setConfirmModal('delete')}
                            >
                                <i className="bi bi-trash"/>
                                <span>{t("recipeDetail.actions.delete")}</span>
                            </button>
                        </div>
                    )}

                </div>
            
            
            </div>

            {/* Ingredients (left) + Steps (right) in a single card, visible at the same time */}
            <div className="recipe-detail__content">

                {/* Ingredients */}
                <section className="recipe-detail__panel recipe-detail__panel--ingredients">
                    <div className="recipe-detail__panel-header">
                        <h2 className="recipe-detail__panel-title">
                            {t("recipeDetail.ingredientsTab.title")}
                            <span className="tab-count">
                                {recipe.ingredients?.length ?? 0}
                            </span>
                        </h2>
                    </div>

                    {/* Servings Adjuster: right above the quantities it scales */}
                    <div className="recipe-detail__servings">
                        <span className="recipe-detail__servings-label">
                            {t("recipeDetail.metadata.servings")}
                        </span>

                        <div
                            className="servings-adjuster"
                            role="group"
                            aria-label={t("recipeDetail.metadata.servingsAdjust")}
                            title={t("recipeDetail.metadata.servingsAdjust")}
                        >
                            <button
                                type="button"
                                className="servings-adjuster__btn"
                                onClick={() => changeServings(-1)}
                                disabled={currentServings <= 1}
                            >
                                <i className="bi bi-dash"></i>
                            </button>

                            <span className="servings-adjuster__value">
                                <i className="bi bi-people-fill" />
                                {currentServings}
                            </span>

                            <button
                                type="button"
                                className="servings-adjuster__btn"
                                onClick={() => changeServings(1)}
                            >
                                <i className="bi bi-plus"></i>
                            </button>
                        </div>
                    </div>
                    <ul className="ingredient-list">

                        {recipe.ingredients?.map(ingredient => (
                            <IngredientItem 
                                key={ingredient.id}
                                ingredient={ingredient}
                                currentServings={currentServings}
                                baseServings={baseServings}
                            />
                        ))}
                    </ul>
                </section>

                {/* Steps */}
                <section className="recipe-detail__panel recipe-detail__panel--steps">
                    <div className="recipe-detail__panel-header">
                        <h2 className="recipe-detail__panel-title">
                            {t("recipeDetail.stepsTab.title")}
                            <span className="tab-count">{recipe.steps?.length ?? 0}</span>
                        </h2>
                    </div>
                    <ol className="step-list">
                        {recipe.steps?.map((step, index) => (
                            <StepItem
                                key={index}
                                step={step}
                                index={index}
                                locale={locale}
                                isAuthor={isAuthor}
                                recipeId={recipe.id}
                            />
                        ))}
                    </ol>
                </section>

            </div>

        </div>

        <ConfirmModal
            open={confirmModal === 'delete'}
            icon="bi-trash"
            variant="danger"
            title={t("confirmations.deleteRecipe.title")}
            message={t("confirmations.deleteRecipe.message")}
            confirmLabel={t("confirmations.deleteRecipe.confirmLabel")}
            onConfirm={confirmDelete}
            onCancel={() => setConfirmModal(null)}
        />

        <ConfirmModal
            open={confirmModal === 'visibility'}
            icon={recipe.public ? "bi-lock" : "bi-globe"}
            variant="warning"
            title={recipe.public ? t("confirmations.makePrivate.title") : t("confirmations.makePublic.title")}
            message={recipe.public ? t("confirmations.makePrivate.message") : t("confirmations.makePublic.message")}
            confirmLabel={recipe.public ? t("confirmations.makePrivate.confirmLabel") : t("confirmations.makePublic.confirmLabel")}
            onConfirm={confirmToggleVisibility}
            onCancel={() => setConfirmModal(null)}
        />

        {saveOpen && (
            <SaveToLibraryModal
                recipeId={recipe.id}
                onClose={() => setSaveOpen(false)}
            />
        )}
    </div>
    );
}

/* One cell of the time box: small label on top, value underneath */
function TimeCell({ icon, label, value, className = "" }) {
    return (
        <div className={`recipe-detail__time-cell ${className}`}>
            <span className="recipe-detail__time-cell-label">
                <i className={`bi ${icon}`} />
                {label}
            </span>
            <span className="recipe-detail__time-cell-value">{value}</span>
        </div>
    );
}

export function IngredientItem({ ingredient, currentServings, baseServings }) {
    const scaleQuantity = (baseQuantity) => {
        if (!baseQuantity) return null;
        const scaled = (baseQuantity * currentServings) / baseServings;
        return Number.isInteger(scaled) ? scaled : scaled.toFixed(2);
    };

    return (
        <li className="ingredient-list__item">
        <span className="ingredient-list__amount">
            {scaleQuantity(ingredient.quantity)}{ingredient.unitAbbreviation}
        </span>

            <div className="ingredient-list__name-wrap">
            <span className="ingredient-list__name">
                {upperFirst(ingredient.ingredientName)}
            </span>

                {ingredient.notes && (
                    <span className="ingredient-list__note-wrap" tabIndex={0}>
                    <button type="button" className="ingredient-list__note-trigger" aria-label="Notes">
                        <i className="bi bi-info-lg" />
                    </button>
                    <span className="ingredient-list__notes">{ingredient.notes}</span>
                </span>
                )}
            </div>
        </li>
    );
}

const STEP_TYPE_LABEL_KEYS = {
    PREPARATION: 'stepLabels.type.preparation',
    COOKING: 'stepLabels.type.cooking',
    WAIT: 'stepLabels.type.wait',
};

/**
 * Full-width band at the top of the recipe image showing its visibility:
 * black with a lock for private recipes, accent with a globe for public ones.
 */
function VisibilityBand({ isPublic, startAction, endAction }) {
    const { t } = useTranslation("recipes");

    return (
    <div className={`recipe-detail__visibility-band recipe-detail__visibility-band--${isPublic ? 'public' : 'private'}`}>
        {startAction}
        <div className="recipe-detail__visibility-label">
            <i className={`bi ${isPublic ? 'bi-globe' : 'bi-lock-fill'}`} aria-hidden="true" />
            <span>{t(`recipeLabels.privacy.${isPublic ? 'public' : 'private'}`)}</span>
        </div>
        {endAction}
    </div>
    );
}

export function StepItem({ step, index, locale, isAuthor, recipeId }) {
    const { t } = useTranslation("recipes");
    const { t: tCommon } = useTranslation("common");
    const typeLabelKey = STEP_TYPE_LABEL_KEYS[step.type];
    const typeModifier = typeLabelKey ? ` step-list__item--${step.type.toLowerCase()}` : '';
    // A step's description is required whenever it *has* a translation for the requested
    // locale, so a missing one only ever means the backend returned no translation row for
    // it (see RecipeStep.getTranslation in the backend) -- i.e. a step added while editing a
    // different language. Title is optional even for a translated step, so it can't be used
    // as the signal on its own.
    const isUntranslated = !step.description;

    return (
    <li className={`step-list__item${typeModifier}${isUntranslated ? ' step-list__item--untranslated' : ''}`}>
        <div className="step-list__number">
            {index + 1}
        </div>
        <div className="step-list__content">
            {isUntranslated ? (
                <div className="step-list__untranslated">
                    <i className="bi bi-translate" />
                    <span>
                        {t("recipeDetail.stepsTab.notTranslated", { language: tCommon("lang." + locale) })}
                    </span>
                    {isAuthor && (
                        <Link
                            className="step-list__untranslated-link"
                            to={`${ROUTES.RECIPE_EDIT.replace(':id', recipeId)}?locale=${locale}`}
                        >
                            {t("recipeDetail.stepsTab.translateStep")}
                            <i className="bi bi-arrow-right" />
                        </Link>
                    )}
                </div>
            ) : (
                <>
                    {step.title && (
                        <h4 className="step-list__title">
                            {step.title}
                        </h4>
                    )}
                    <p className="step-list__description">
                        {step.description}
                    </p>
                </>
            )}

            <div className="step-list__meta">
                {typeLabelKey && (
                    <span className={`step-list__type-badge step-list__type-badge--${step.type.toLowerCase()}`}>
                        {t(typeLabelKey)}
                    </span>
                )}
                {step.durationMinutes > 0 && (
                    <span className="step-list__duration">{step.durationMinutes} min</span>
                )}
            </div>
        </div>

        {step.imagePath && (
            <img
                className="step-list__image"
                src={MediaService.getImageUrl(step.imagePath)}
                alt=""
            />
        )}
    </li>
    );
}