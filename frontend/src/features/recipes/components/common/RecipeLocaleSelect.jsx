import { useEffect, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { SUPPORTED_LOCALES } from "../../constants";

export default function RecipeLocaleSelect({ availableLocales, missingLocales, locale, changeLocale, canAddLanguage, onAddLocale, className = "" }) {
    const { t } = useTranslation("recipes");
    const { t: tCommon } = useTranslation("common");
    const [open, setOpen] = useState(false);
    const rootRef = useRef(null);

    useEffect(() => {
        if (!open) return;

        const handleClickOutside = (event) => {
            if (rootRef.current && !rootRef.current.contains(event.target)) {
                setOpen(false);
            }
        };

        document.addEventListener('mousedown', handleClickOutside);
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, [open]);

    const currentLocaleMeta = SUPPORTED_LOCALES.find(l => l.value === locale);

    const selectLocale = (newLocale) => {
        setOpen(false);
        changeLocale(newLocale);
    };

    const selectAddLocale = (newLocale) => {
        setOpen(false);
        onAddLocale(newLocale);
    };

    return (
    <div className={`recipe-locale-select ${className}`} ref={rootRef}>
        <button
            type="button"
            className="recipe-locale-select__trigger"
            onClick={() => setOpen(o => !o)}
            aria-expanded={open}
            aria-label={t("recipeDetail.actions.changeLanguage")}
        >
            {currentLocaleMeta && (
                <img src={currentLocaleMeta.flag} alt="" className="recipe-locale-select__flag" />
            )}
            <span>{locale.toUpperCase()}</span>
            <i className={`bi bi-chevron-down recipe-locale-select__chevron ${open ? 'recipe-locale-select__chevron--open' : ''}`} />
        </button>

        {open && (
            <div className="recipe-locale-select__dropdown">
                {availableLocales.map(lcl => {
                    const meta = SUPPORTED_LOCALES.find(l => l.value === lcl);
                    const isActive = lcl === locale;
                    return (
                        <button
                            key={lcl}
                            type="button"
                            className={`recipe-locale-select__option ${isActive ? 'recipe-locale-select__option--active' : ''}`}
                            onClick={() => selectLocale(lcl)}
                        >
                            {meta && <img src={meta.flag} alt="" className="recipe-locale-select__flag" />}
                            <span>{meta ? tCommon(meta.labelKey) : lcl.toUpperCase()}</span>
                            {isActive && <i className="bi bi-check-lg recipe-locale-select__check" />}
                        </button>
                    );
                })}

                {canAddLanguage && (
                    <>
                        <div className="recipe-locale-select__divider" />
                        {missingLocales.map(lcl => (
                            <button
                                key={lcl.value}
                                type="button"
                                className="recipe-locale-select__option recipe-locale-select__option--add"
                                onClick={() => selectAddLocale(lcl.value)}
                            >
                                <img src={lcl.flag} alt="" className="recipe-locale-select__flag" />
                                <span>{tCommon(lcl.labelKey)}</span>
                                <i className="bi bi-plus-lg recipe-locale-select__add-icon" />
                            </button>
                        ))}
                    </>
                )}
            </div>
        )}
    </div>
    );
}
