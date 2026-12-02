import { useTranslation } from "react-i18next";
import useIngredientSearch from "../../../catalog/hooks/useIngredientSearch";
import { useEffect, useRef, useState } from "react";
import { getTranslatedName } from "../../../../utils/helpers";

export default function IngredientAutocomplete({
    value,
    onSelect,
    onChange,
    isInvalid,
    locale
}) {
    const { t } = useTranslation("recipes");
    const { ingredients, loading, search, clear } = useIngredientSearch(locale);
    const [open, setOpen] = useState(false);
    const wrapperRef = useRef(null);

    const handleChange = (e) => {
        const val = e.target.value;
        onChange(val);
        search(val);
        setOpen(true);
    }

    const handleSelect = (ingredient) => {
        onSelect({
            ingredientId: ingredient.id,
            ingredientName: getTranslatedName(ingredient.translation, locale),
            allergens: ingredient.allergens
        });
        clear();
        setOpen(false);
    };

    useEffect(() => {
        
        const handleClickOutside = (e) => {
            if (wrapperRef.current && !wrapperRef.current.contains(e.target)) {
                setOpen(false);
            }
        };
        
        document.addEventListener('mousedown', handleClickOutside);

        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, []);

    const showDropdown = open && (loading || ingredients.length > 0);

    return (
        <div className="ingredient-autocomplete" ref={wrapperRef}>
            <input 
                type="text"
                className={`form-control aa-input ${isInvalid ? 'is-invalid' : ''}`}
                placeholder={t('recipeCreate.wizard.form.placeholders.ingredientName')}
                value={value}
                onChange={handleChange}
                onFocus={() => value?.length >= 2 && setOpen(true)}
                autoComplete="off"
            />

            {showDropdown && (
                <ul className="ingredient-autocomplete__dropdown">
                    
                    {loading && (
                        <li className="ingredient-autocomplete__item ingredient-autocomplete__item-loading">
                            <i className="bi bi-hourglass-split"></i>
                            {t('search.searching')}
                        </li>
                    )}

                    {!loading && ingredients.map(ingredient => {
                        const categoryName = getTranslatedName(ingredient.category?.translations, locale);

                        return (
                            <li
                                key={ingredient.id}
                                className="ingredient-autocomplete__item"
                                onMouseDown={() => handleSelect(ingredient)}
                            >
                                <span className="ingredient-autocomplete__name">
                                    {getTranslatedName(ingredient.translation, locale)}
                                    {categoryName && (
                                        <span className="ingredient-autocomplete__category">
                                            ({categoryName})
                                        </span>
                                    )}
                                </span>

                            </li>
                        );
                    })}

                    {!loading && ingredients.length === 0 && (
                        <li className="ingredient-autocomplete__item ingredient-autocomplete__item-empty">
                            {t('search.noResults')}
                        </li>
                    )}

                </ul>
            )}
        </div>
    );

}