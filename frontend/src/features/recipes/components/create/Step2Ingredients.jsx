import { useTranslation } from "react-i18next";
import { getTranslatedName, upperFirst, validationMessage } from "../../../../utils/helpers";
import useMeasurementUnits from "../../../catalog/hooks/useMeasurementUnits";
import IngredientAutocomplete from "./IngredientAutocomplete";
import AllergenIcons from "../../../catalog/components/AllergenIcons";

const TYPE_LABELS = { WEIGHT: 'Weight', VOLUME: 'Volume', UNIT: 'Unit', OTHER: 'Other' };

export default function Step2Ingredients({
    formData,
    errors,
    ingredientDraft,
    ingredientDraftErrors,
    editingIngredientIndex,
    updateIngredientDraft,
    selectIngredientForEdit,
    cancelIngredientEdit,
    saveIngredientDraft,
    removeIngredient,
    registerIngredientAllergens,
    previewAllergens
}) {
    const { t } = useTranslation("recipes");
    const { units, loading: unitsLoading } = useMeasurementUnits(null, formData.locale);

    const isEditing = editingIngredientIndex !== null;
    const selectedUnit = ingredientDraft.unitId ? units.find(u => u.id === ingredientDraft.unitId) : null;
    const isUnitType = selectedUnit?.type === 'UNIT';
    const unitsByType = Object.groupBy(units, unit => unit.type);

    return (
    <div className="wizard-step-content">

        {/* Ingredients Error (if any) */}
        {errors.ingredients && (
            <div className="aa-alert aa-alert--error mb-3">
                <i className="bi bi-exclamation-circle"></i>
                {validationMessage(t, errors.ingredients)}
            </div>
        )}

        <div className="ingredient-allergen-preview mb-3">
            <span className="ingredient-allergen-preview__label">
                {t("allergenLabels.preview")}
            </span>
            {previewAllergens.length > 0 ? (
                <AllergenIcons allergens={previewAllergens} locale={formData.locale} size="md" />
            ) : (
                <span className="ingredient-allergen-preview__empty">
                    {t("allergenLabels.none")}
                </span>
            )}
        </div>

        <div className="ingredient-columns">

            {/* Ingredient Form (add / edit) */}
            <div className="ingredient-columns__form">
                <div className="ingredient-form">

                    <div className="ingredient-form__field">
                        <span className="aa-label">
                            {t("ingredientLabels.name")}
                            <span className="aa-required">*</span>
                        </span>
                        <IngredientAutocomplete
                            value={ingredientDraft.ingredientName}
                            isInvalid={!!ingredientDraftErrors.ingredientId}
                            locale={formData.locale}
                            onChange={(val) => updateIngredientDraft("ingredientName", val)}
                            onSelect={({ ingredientId, ingredientName, allergens }) => {
                                updateIngredientDraft('ingredientId', ingredientId);
                                updateIngredientDraft('ingredientName', ingredientName);
                                registerIngredientAllergens(ingredientId, allergens);
                            }}
                        />
                    </div>

                    <div className="ingredient-form__row">
                        <div className="ingredient-form__quantity">
                            <span className="aa-label">
                                {t("ingredientLabels.quantity")}
                                <span className="aa-required">*</span>
                            </span>
                            <input
                                type="number"
                                className={`form-control aa-input ${ingredientDraftErrors.quantity ? 'is-invalid' : ''}`}
                                placeholder="0"
                                min={isUnitType ? 1 : 0.01}
                                step={isUnitType ? 1 : 0.01}
                                value={ingredientDraft.quantity}
                                onChange={e => updateIngredientDraft("quantity", e.target.value)}
                            />
                        </div>

                        <div className="ingredient-form__unit">
                            <span className="aa-label">
                                {t("ingredientLabels.unit")}
                                <span className="aa-required">*</span>
                            </span>
                            <select
                                className={`form-select aa-input ${ingredientDraftErrors.unitId ? 'is-invalid' : ''}`}
                                value={ingredientDraft.unitId ?? ''}
                                onChange={e => updateIngredientDraft('unitId', Number(e.target.value))}
                                disabled={unitsLoading}
                            >
                                <option value="">
                                    {unitsLoading ? '...' : t('recipeCreate.wizard.form.placeholders.unit')}
                                </option>
                                {Object.entries(unitsByType).map(([type, typeUnits]) => (
                                    <optgroup key={type} label={TYPE_LABELS[type] ?? type}>
                                        {typeUnits.map(unit => (
                                            <option key={unit.id} value={unit.id}>
                                                {getTranslatedName(unit.translations, formData.locale)} ({unit.abbreviation})
                                            </option>
                                        ))}
                                    </optgroup>
                                ))}
                            </select>
                        </div>
                    </div>

                    <div className="ingredient-form__field">
                        <span className="aa-label">
                            {t("ingredientLabels.notes")}
                        </span>
                        <input
                            type="text"
                            className="form-control aa-input"
                            placeholder={t('recipeCreate.wizard.form.placeholders.note')}
                            value={ingredientDraft.notes}
                            onChange={e => updateIngredientDraft("notes", e.target.value)}
                        />
                    </div>

                    <div className="ingredient-form__actions">
                        {isEditing && (
                            <button
                                type="button"
                                className="aa-btn-icon"
                                onClick={cancelIngredientEdit}
                                title={t('recipeCreate.wizard.nav.cancel')}
                            >
                                <i className="bi bi-x-lg"></i>
                            </button>
                        )}
                        <button
                            type="button"
                            className="btn aa-primary ingredient-form__submit"
                            onClick={saveIngredientDraft}
                        >
                            <i className={`bi ${isEditing ? 'bi-check-lg' : 'bi-plus-lg'}`}></i>
                            {isEditing ? t('recipeCreate.wizard.actions.save') : t('recipeCreate.wizard.actions.addIngredient')}
                        </button>
                    </div>

                </div>
            </div>

            {/* Added Ingredients as cards */}
            <div className="ingredient-columns__side">

                <div className="ingredient-columns__list">
                    {formData.ingredients.length > 0 ? (
                        <ul className="ingredient-list ingredient-list--wizard">
                            {formData.ingredients.map((ingredient, index) => (
                                <IngredientListItem
                                    key={index}
                                    ingredient={ingredient}
                                    units={units}
                                    isEditing={editingIngredientIndex === index}
                                    onSelect={() => selectIngredientForEdit(index)}
                                    onRemove={() => removeIngredient(index)}
                                />
                            ))}
                        </ul>
                    ) : (
                        <p className="ingredient-columns__empty">{t('recipeDetail.ingredientsTab.empty')}</p>
                    )}
                </div>

            </div>

        </div>

    </div>
    );
}

function IngredientListItem({ ingredient, units, isEditing, onSelect, onRemove }) {
    const { t } = useTranslation("recipes");
    const unit = ingredient.unitId ? units.find(u => u.id === ingredient.unitId) : null;

    return (
    <li
        className={`ingredient-list__item ${isEditing ? 'ingredient-list__item--editing' : ''}`}
        onClick={onSelect}
    >
        <span className="ingredient-list__amount">
            {ingredient.quantity}{unit?.abbreviation}
        </span>

        <div className="ingredient-list__name-wrap">
            <span className="ingredient-list__name">
                {upperFirst(ingredient.ingredientName)}
            </span>

            {ingredient.notes && (
                <span className="ingredient-list__note-wrap" tabIndex={0}>
                    <button
                        type="button"
                        className="ingredient-list__note-trigger"
                        aria-label="Notes"
                        onClick={e => e.stopPropagation()}
                    >
                        <i className="bi bi-info-lg" />
                    </button>
                    <span className="ingredient-list__notes">{ingredient.notes}</span>
                </span>
            )}
        </div>

        <button
            type="button"
            className="aa-btn-icon aa-btn-icon--primary wizard-list__delete-btn"
            onClick={(e) => { e.stopPropagation(); onRemove(); }}
            title={t('recipeCreate.wizard.actions.remove')}
        >
            <i className="bi bi-x-lg"></i>
        </button>
    </li>
    );
}