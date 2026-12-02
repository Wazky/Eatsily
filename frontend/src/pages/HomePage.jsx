import { useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useNavigate } from "react-router-dom";
import { ROUTES } from "../constants/routes";
import RecipeGrid from "../features/recipes/components/list/RecipeGrid";
import useRecipes from "../features/recipes/hooks/useRecipes";
import { parseRecipeFilters } from "../features/recipes/utils/recipeFilters";
import SaveToLibraryModal from "../features/library/components/SaveToLibraryModal";

const RECENT_RECIPES_LIMIT = 4;

export default function HomePage() {
    const { t, i18n } = useTranslation("home");
    const { t: tLibrary } = useTranslation("library");
    const navigate = useNavigate();
    const [query, setQuery] = useState("");
    const [recipeToSave, setRecipeToSave] = useState(null);

    const filters = useMemo(
        () => parseRecipeFilters(new URLSearchParams(), i18n.language),
        [i18n.language]
    );
    const { recipes, loading, error } = useRecipes(filters);

    const handleSearch = (event) => {
        event.preventDefault();
        const title = query.trim();
        navigate(title ? `${ROUTES.RECIPES}?${new URLSearchParams({ title })}` : ROUTES.RECIPES);
    };

    const getActions = (recipe) => [
        {
            label: tLibrary("save.button"),
            icon: "bi bi-bookmark-plus",
            onClick: () => setRecipeToSave(recipe.id)
        }
    ];

    const renderRecentRecipes = () => {
        if (loading) {
            return <p className="loading-text">{t("recent.loading")}</p>;
        }
        if (error) {
            return <p className="error-text">{t("recent.error")}</p>;
        }
        return (
            <RecipeGrid
                recipes={recipes.slice(0, RECENT_RECIPES_LIMIT)}
                getActions={getActions}
                emptyState="comunity"
                locale={filters.locale}
            />
        );
    };

    return (
    <div className="page-container">

        <section className="home-hero">
            <h1 className="home-hero__title">{t("hero.title")}</h1>
            <form className="home-hero__search" onSubmit={handleSearch}>
                <input
                    type="search"
                    className="home-hero__input"
                    value={query}
                    onChange={(event) => setQuery(event.target.value)}
                    placeholder={t("hero.placeholder")}
                    aria-label={t("hero.placeholder")}
                />
                <button type="submit" className="btn aa-accent home-hero__submit">
                    {t("hero.submit")}
                </button>
            </form>
        </section>

        <section>
            <div className="home-section__header">
                <h2 className="home-section__title">{t("recent.title")}</h2>
                <Link to={ROUTES.RECIPES} className="home-section__link">
                    {t("recent.viewAll")} <i className="bi bi-chevron-right"></i>
                </Link>
            </div>
            {renderRecentRecipes()}
        </section>

        {recipeToSave !== null && (
            <SaveToLibraryModal
                recipeId={recipeToSave}
                onClose={() => setRecipeToSave(null)}
            />
        )}

    </div>
    );
}