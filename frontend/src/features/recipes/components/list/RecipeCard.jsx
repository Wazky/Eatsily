import { useTranslation } from "react-i18next";
import { PlaceholderIcon, ActiveTimeIcon, TotalTimeIcon, ServingsIcon, IngredientsIcon, StepsIcon, LockIcon, DifficultyBadge, LunchBoxBadge, PrivateIndicator } from "./RecipeCardComponents";
import KebabMenu from "../../../../shared/components/KebabMenu";
import MediaService from "../../../../services/media/MediaService";
import AllergenIcons from "../../../catalog/components/AllergenIcons";

/**
 * Component for displaying a recipe card in the recipe list.
 * Shows recipe image, title, description, metadata (time and servings), author and privacy status.
 * Also includes badges for difficulty and lunchbox status.
 * 
 * @param {Object} recipe - The recipe object containing all necessary data to display.
 * @param {Function} onDelete - Optional callback function to handle recipe deletion.
 * @param {Function} onToggleVisibility - Optional callback function to handle toggling recipe visibility.
 * @returns {JSX.Element} The rendered recipe card component.
 */
export default function RecipeCard({ recipe, onCardClick, actions = [] }) {
    const { t } = useTranslation("recipes");
    const initials = recipe.authorUsername.slice(0,2).toUpperCase();

    return (
    <div 
        className={`recipe-card shadow-sm ${!recipe.public ? 'recipe-card--private' : ''}`} 
        onClick={onCardClick}
        role={onCardClick ? "button" : undefined}
        style={onCardClick ? { cursor : 'pointer' } : undefined}
    >

        {/* Image Section: Recipe Image and Badges */}
        <div className="recipe-card__image">

            {/* Recipe image or placeholder */}
            {recipe.imagePath
                ? <img src={MediaService.getImageUrl(recipe.imagePath)} alt={recipe.title} />
                : <PlaceholderIcon />
            }

            {/* Badges (Difficulty, Lunchbox) */}
            <div className="recipe-card__badges" >
                {recipe.difficulty && <DifficultyBadge difficulty={recipe.difficulty} />}
                {recipe.lunchbox && <LunchBoxBadge />}
            </div>
            
            {/* Private indicator (bottom-left of the image) */}
            {!recipe.public && <PrivateIndicator />}

            {/* Kebab Menu for actions */}
            <div className="recipe-card__menu" onClick={e => e.stopPropagation()}>
                <KebabMenu actions={actions} />
            </div>

        </div>

        {/* Body Section: Title, Description and Metadata */}
        <div className="recipe-card__body">
        
            <h3 className="recipe-card__title">{recipe.title}</h3>
            <p className="recipe-card__description">{recipe.description}</p>
        
            {/* Details: metadata (left) | allergens (right) */}
            <div className="recipe-card__details">

                {/* Metadata, grouped by type: times on one row, quantities on the next */}
                <div className="recipe-card__meta">
                    <div className="recipe-card__meta-row">
                        <span className="meta-item">
                            <ActiveTimeIcon />
                            {t("recipeList.recipeGrid.recipeCard.metadata.activeTime", { time: recipe.activeTime })}
                        </span>
                        <span className="meta-item">
                            <TotalTimeIcon />
                            {t("recipeList.recipeGrid.recipeCard.metadata.totalTime", { time: recipe.totalTime })}
                        </span>
                    </div>
                    <div className="recipe-card__meta-row">
                        <span className="meta-item">
                            <ServingsIcon />
                            {t("recipeList.recipeGrid.recipeCard.metadata.servings", { count: recipe.servings })}
                        </span>
                        <span className="meta-item">
                            <IngredientsIcon />
                            {t("recipeList.recipeGrid.recipeCard.metadata.ingredients", { count: recipe.ingredientCount })}
                        </span>
                        <span className="meta-item">
                            <StepsIcon />
                            {t("recipeList.recipeGrid.recipeCard.metadata.steps", { count: recipe.stepCount })}
                        </span>
                    </div>
                </div>
                
                {recipe.allergens?.length > 0 && (
                    <div className="recipe-card__allergens">
                        <AllergenIcons allergens={recipe.allergens} size="sm" max={4} />
                    </div>
                )}

            </div>

        </div>
        
        {/* Footer Section: Author */}
        <div className="recipe-card__footer">

            <div className="recipe-card__author">
                <div className="author-avatar">{initials}</div>
                {recipe.authorUsername}
            </div>

        </div>
    
    </div>
    );
}