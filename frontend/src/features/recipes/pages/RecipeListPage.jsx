import { useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { useSearchParams } from "react-router-dom";
import RecipeFilters from "../components/list/RecipeFilters";
import RecipeGrid from "../components/list/RecipeGrid";
import RecipeSearchBar from "../components/list/RecipeSearchBar";
import useRecipes from "../hooks/useRecipes";
import { countActiveFilters, parseRecipeFilters, toRecipeQuery } from "../utils/recipeFilters";
import SaveToLibraryModal from "../../library/components/SaveToLibraryModal";

export default function RecipesListPage() {
    const { t, i18n } = useTranslation("recipes");
    const { t: tLibrary } = useTranslation("library");
    const [searchParams, setSearchParams] = useSearchParams();
    const [filtersOpen, setFiltersOpen] = useState(false);
    const [recipeToSave, setRecipeToSave] = useState(null);

    // The URL is the source of truth for the search; without a locale in it, the app language is used
    const filters = useMemo(
        () => parseRecipeFilters(searchParams, i18n.language),
        [searchParams, i18n.language]
    );
    const isSearching = countActiveFilters(filters) > 0;

    const { recipes, loading } = useRecipes(filters);

    const handleFiltersChange = (newFilters) => {
        const query = toRecipeQuery(newFilters);
        // Don't pin the locale in the URL until the user picks one, so the list keeps following the app language
        if (!searchParams.has('locale') && newFilters.locale === i18n.language) {
            delete query.locale;
        }
        setSearchParams(query);
    };

    const getActions = (recipe) => [
        {
            label: tLibrary("save.button"),
            icon: "bi bi-bookmark-plus",
            onClick: () => setRecipeToSave(recipe.id)
        }
    ];

    return (
    <div className="page-container">

        <RecipeSearchBar
            key={filters.title}
            filters={filters}
            onChange={handleFiltersChange}
            filtersOpen={filtersOpen}
            onToggleFilters={() => setFiltersOpen(open => !open)}
            resultsText={t("recipeList.foundRecipes", { count: recipes.length })}
        />

        {filtersOpen && (
            <RecipeFilters filters={filters} onChange={handleFiltersChange} />
        )}

        { loading
            ? <p className="loading-text">{t("recipeList.loadingRecipes")}</p>
            : <RecipeGrid
                recipes={recipes}
                getActions={getActions}
                emptyState={isSearching ? 'search' : 'comunity'}
                locale={filters.locale}
            />
        }

        {recipeToSave !== null && (
            <SaveToLibraryModal
                recipeId={recipeToSave}
                onClose={() => setRecipeToSave(null)}
            />
        )}

    </div>
    );

}