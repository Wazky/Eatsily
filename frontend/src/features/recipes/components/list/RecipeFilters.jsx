import { useState } from "react";
import { useTranslation } from "react-i18next";
import useAllergens from "../../../catalog/hooks/useAllergens";
import useIngredients from "../../../catalog/hooks/useIngredients";
import { ALLERGEN_ICONS } from "../../../catalog/constants/allergenIcons";
import { getTranslatedName } from "../../../../utils/helpers";
import { countPanelFilters } from "../../utils/recipeFilters";
import IngredientAutocomplete from "../create/IngredientAutocomplete";

const MAX_TIME_PRESETS = [15, 30, 60, 120];

const DIFFICULTIES = [
    { value: 'EASY',   labelKey: 'recipeLabels.difficulty.easy' },
    { value: 'MEDIUM', labelKey: 'recipeLabels.difficulty.medium' },
    { value: 'HARD',   labelKey: 'recipeLabels.difficulty.hard' }
];

const toggleValue = (list, value) =>
    list.includes(value) ? list.filter(item => item !== value) : [...list, value];

/**
 * Filters panel of the recipe list (opened from the search bar).
 * Every change is applied immediately. Ingredient and allergen names are shown in the app language;
 * the filters themselves use ids/codes, so they work with any recipe language.
 *
 * @param {Object} filters - Current filters object (see utils/recipeFilters.js).
 * @param {Function} onChange - Called with the new filters object.
 */
export default function RecipeFilters({ filters, onChange }) {
    const { t, i18n } = useTranslation("recipes");
    const locale = i18n.language;
    const [ingredientDraft, setIngredientDraft] = useState('');
    const [allergensOpen, setAllergensOpen] = useState(false);

    const { allergens } = useAllergens(locale);
    const { ingredients: catalog } = useIngredients(locale, filters.ingredients.length > 0);

    const update = (changes) => onChange({ ...filters, ...changes });

    const ingredientName = (id) => {
        const ingredient = catalog.find(item => item.id === id);
        return getTranslatedName(ingredient?.translation, locale) || `#${id}`;
    };

    const handleSelectIngredient = ({ ingredientId }) => {
        setIngredientDraft('');
        if (!filters.ingredients.includes(ingredientId)) {
            update({ ingredients: [...filters.ingredients, ingredientId] });
        }
    };

    const maxTimeOptions = filters.maxTime && !MAX_TIME_PRESETS.includes(filters.maxTime)
        ? [...MAX_TIME_PRESETS, filters.maxTime].sort((a, b) => a - b)
        : MAX_TIME_PRESETS;

    const formatMaxTime = (minutes) => minutes >= 60 && minutes % 60 === 0
        ? t("recipeList.search.panel.maxHours", { count: minutes / 60 })
        : t("recipeList.search.panel.maxMinutes", { count: minutes });

    return (
    <section className="recipe-filters">

        <div className="recipe-filters__columns">
            <div className="recipe-filters__rows">
                <p className="recipe-filters__label">{t("recipeList.search.panel.maxTime")}</p>
                <div className="recipe-filters__chips">
                    {maxTimeOptions.map(minutes => (
                        <FilterChip
                            key={minutes}
                            active={filters.maxTime === minutes}
                            onClick={() => update({ maxTime: filters.maxTime === minutes ? null : minutes })}
                        >
                            {formatMaxTime(minutes)}
                        </FilterChip>
                    ))}
                </div>

                <p className="recipe-filters__label">{t("recipeLabels.difficulty.label")}</p>
                <div className="recipe-filters__chips">
                    {DIFFICULTIES.map(difficulty => (
                        <FilterChip
                            key={difficulty.value}
                            active={filters.difficulties.includes(difficulty.value)}
                            onClick={() => update({ difficulties: toggleValue(filters.difficulties, difficulty.value) })}
                        >
                            {t(difficulty.labelKey)}
                        </FilterChip>
                    ))}
                </div>

                <p className="recipe-filters__label">{t("recipeList.search.panel.other")}</p>
                <div className="recipe-filters__chips">
                    <FilterChip active={filters.lunchbox} onClick={() => update({ lunchbox: !filters.lunchbox })}>
                        <i className="bi bi-bag" />
                        {t("recipeLabels.lunchbox")}
                    </FilterChip>
                </div>
            </div>

            <div className="recipe-filters__group">
                <p className="recipe-filters__label">{t("recipeList.search.panel.ingredients")}</p>
                <div className="recipe-filters__ingredients">
                    <IngredientAutocomplete
                        value={ingredientDraft}
                        onChange={setIngredientDraft}
                        onSelect={handleSelectIngredient}
                        locale={locale}
                    />
                    {filters.ingredients.map(id => (
                        <span key={id} className="recipe-filters__ingredient-chip">
                            {ingredientName(id)}
                            <button
                                type="button"
                                className="recipe-filters__chip-remove"
                                onClick={() => update({ ingredients: filters.ingredients.filter(item => item !== id) })}
                                aria-label={t("recipeList.search.panel.removeIngredient", { name: ingredientName(id) })}
                            >
                                <i className="bi bi-x" />
                            </button>
                        </span>
                    ))}
                </div>
            </div>
        </div>

        <div className="recipe-filters__footer">
            <button
                type="button"
                className="recipe-filters__allergens-toggle"
                onClick={() => setAllergensOpen(open => !open)}
                aria-expanded={allergensOpen}
            >
                {t("recipeList.search.panel.excludeAllergens")}
                {filters.excludedAllergens.length > 0 && (
                    <span className="recipe-filters__count">{filters.excludedAllergens.length}</span>
                )}
                <i className={`bi ${allergensOpen ? 'bi-chevron-up' : 'bi-chevron-down'}`} />
            </button>

            <button
                type="button"
                className="btn aa-outline-primary recipe-filters__clear"
                onClick={() => update({ ingredients: [], excludedAllergens: [], maxTime: null, difficulties: [], lunchbox: false })}
                disabled={countPanelFilters(filters) === 0}
            >
                <i className="bi bi-arrow-counterclockwise" />
                {t("recipeList.search.panel.clear")}
            </button>
        </div>

        {allergensOpen && (
            <div className="recipe-filters__chips">
                {allergens.map(allergen => (
                    <FilterChip
                        key={allergen.id}
                        active={filters.excludedAllergens.includes(allergen.code)}
                        onClick={() => update({ excludedAllergens: toggleValue(filters.excludedAllergens, allergen.code) })}
                    >
                        {ALLERGEN_ICONS[allergen.code] && (
                            <img src={ALLERGEN_ICONS[allergen.code]} alt="" className="recipe-filters__allergen-icon" />
                        )}
                        {getTranslatedName(allergen.translations, locale) || allergen.code}
                    </FilterChip>
                ))}
            </div>
        )}

    </section>
    );
}

function FilterChip({ active, onClick, children }) {
    return (
        <button
            type="button"
            className={`recipe-filters__chip ${active ? 'recipe-filters__chip--active' : ''}`}
            onClick={onClick}
            aria-pressed={active}
        >
            {children}
        </button>
    );
}