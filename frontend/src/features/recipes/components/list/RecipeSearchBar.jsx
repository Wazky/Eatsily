import { useState } from "react";
import { useTranslation } from "react-i18next";
import { SUPPORTED_LOCALES } from "../../constants";
import { countPanelFilters } from "../../utils/recipeFilters";
import RecipeLocaleSelect from "../common/RecipeLocaleSelect";

/**
 * Search bar of the recipe list: title input, results summary, search language and the button that opens the filters panel.
 * The title is applied on Enter / search button (not on every key stroke); the language applies immediately.
 *
 * @param {Object} filters - Current filters object (see utils/recipeFilters.js).
 * @param {Function} onChange - Called with the new filters object.
 * @param {boolean} filtersOpen - Whether the filters panel is open.
 * @param {Function} onToggleFilters - Opens / closes the filters panel.
 * @param {string} resultsText - Results summary shown at the start of the second row ("Found N recipes").
 */
export default function RecipeSearchBar({ filters, onChange, filtersOpen, onToggleFilters, resultsText }) {
    const { t } = useTranslation("recipes");
    const [title, setTitle] = useState(filters.title);

    const panelFilterCount = countPanelFilters(filters);

    const handleSubmit = (event) => {
        event.preventDefault();
        onChange({ ...filters, title: title.trim() });
    };

    const handleClearTitle = () => {
        setTitle('');
        onChange({ ...filters, title: '' });
    };

    return (
    <form className="recipe-search" role="search" onSubmit={handleSubmit}>

        <div className="recipe-search__query">
            <div className="recipe-search__title">
                <i className="bi bi-search recipe-search__title-icon" />
                <input
                    type="text"
                    className="form-control aa-input recipe-search__input"
                    placeholder={t("recipeList.search.placeholder")}
                    value={title}
                    onChange={(event) => setTitle(event.target.value)}
                />
                {title && (
                    <button
                        type="button"
                        className="recipe-search__clear"
                        onClick={handleClearTitle}
                        title={t("recipeList.search.clear")}
                        aria-label={t("recipeList.search.clear")}
                    >
                        <i className="bi bi-x-lg" />
                    </button>
                )}
            </div>

            <button type="submit" className="btn aa-primary recipe-search__submit">
                {t("recipeList.search.submit")}
            </button>
        </div>

        <div className="recipe-search__options">
            <p className="page-title">{resultsText}</p>

            <div className="recipe-search__controls">
                <span className="recipe-search__options-label">
                    {t("recipeList.search.language")}
                </span>
                <RecipeLocaleSelect
                    className="recipe-locale-select--field"
                    availableLocales={SUPPORTED_LOCALES.map(locale => locale.value)}
                    locale={filters.locale}
                    changeLocale={(locale) => onChange({ ...filters, locale })}
                />

                <button
                    type="button"
                    className={`recipe-search__filters-toggle ${filtersOpen ? 'recipe-search__filters-toggle--open' : ''}`}
                    onClick={onToggleFilters}
                    aria-expanded={filtersOpen}
                >
                    <i className="bi bi-sliders" />
                    {t("recipeList.search.filters")}
                    {panelFilterCount > 0 && (
                        <span className="recipe-search__filters-count">{panelFilterCount}</span>
                    )}
                    <i className={`bi ${filtersOpen ? 'bi-chevron-up' : 'bi-chevron-down'}`} />
                </button>
            </div>
        </div>

    </form>
    );
}