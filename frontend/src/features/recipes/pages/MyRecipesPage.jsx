import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import RecipeGrid from "../components/list/RecipeGrid";
import useMyRecipes from "../hooks/useMyRecipes";
import ConfirmModal from "../../../shared/components/ConfirmModal";
import SaveToLibraryModal from "../../library/components/SaveToLibraryModal";

export default function MyRecipesPage() {
    const { t } = useTranslation("recipes");
    const { t: tLibrary } = useTranslation("library");
    const navigate = useNavigate();
    const {
        recipes,
        loading,
        error,
        deleteRecipe,
        toggleRecipeVisibility
    } = useMyRecipes();

    const [recipeToDelete, setRecipeToDelete] = useState(null);
    const [recipeToSave, setRecipeToSave] = useState(null);

    const handleDelete = (recipeId) => {
        setRecipeToDelete(recipeId);
    };

    const confirmDelete = async () => {
        const recipeId = recipeToDelete;
        setRecipeToDelete(null);
        await deleteRecipe(recipeId);
    };

    const handleToggleVisibility = async (recipeId, currentVisibility) => {
        await toggleRecipeVisibility(recipeId, !currentVisibility);
    };

    const getActions = (recipe) => [
        {
            label: tLibrary("save.button"),
            icon: "bi bi-bookmark-plus",
            onClick: () => setRecipeToSave(recipe.id)
        },
        {
            label: t("recipeList.recipeGrid.recipeCard.actions.edit"),
            icon: "bi bi-pencil",
            onClick: () => navigate(ROUTES.RECIPE_EDIT.replace(':id', recipe.id))
        },
        {
            label: recipe.public ? t("recipeList.recipeGrid.recipeCard.actions.makePrivate") : t("recipeList.recipeGrid.recipeCard.actions.makePublic"),
            icon: recipe.public ? "bi bi-lock" : "bi bi-globe",
            onClick: () => handleToggleVisibility(recipe.id, recipe.public)
        },
        {
            label: t("recipeList.recipeGrid.recipeCard.actions.delete"),
            icon: "bi bi-trash",
            danger: true,
            onClick: () => handleDelete(recipe.id)
        }
    ];

    return (
    <div className="page-container">

        {recipes.length > 0 && (
        <div className="page-header">

            <p className="page-title">
                {t("recipeList.myRecipes", { count: recipes.length })}
            </p>

            <button className="btn aa-primary aa-lg" onClick={() => navigate(ROUTES.RECIPE_CREATE)}>
                {t("createNewRecipe")}
            </button>    
        </div>                
        )}

        { error && <p className="error-text">{error}</p>}

        { loading
            ? <p className="loading-text">{t("loadingYourRecipes")}</p>
            : <RecipeGrid
                recipes={recipes}
                getActions={getActions}
                emptyState="myRecipes"
            />
        }

        <ConfirmModal
            open={recipeToDelete !== null}
            icon="bi-trash"
            variant="danger"
            title={t("confirmations.deleteRecipe.title")}
            message={t("confirmations.deleteRecipe.message")}
            confirmLabel={t("confirmations.deleteRecipe.confirmLabel")}
            onConfirm={confirmDelete}
            onCancel={() => setRecipeToDelete(null)}
        />

        {recipeToSave !== null && (
            <SaveToLibraryModal
                recipeId={recipeToSave}
                onClose={() => setRecipeToSave(null)}
            />
        )}

    </div>
    );

}