import { useTranslation } from "react-i18next";
import { ALLERGEN_ICONS } from "../constants/allergenIcons";
import { getTranslatedName } from "../../../utils/helpers";

/**
 * Renders a row of allergen icons, each with a tooltip showing the translated allergen name.
 * Renders nothing if there are no allergens.
 *
 * @param {Object[]} allergens - Allergens as returned by the API (AllergenResponse shape: {id, code, translations}).
 * @param {string} [locale] - Locale to translate allergen names into. Falls back to the current UI language.
 * @param {'sm'|'md'} [size] - Icon size variant.
 * @param {number} [max] - Optional maximum number of slots. If there are more allergens, the last slot
 *                         becomes a "+K" chip whose tooltip lists the hidden ones.
 */
export default function AllergenIcons({ allergens, locale, size = "md", max }) {
    const { i18n } = useTranslation();
    const resolvedLocale = locale || i18n.language;

    if (!allergens || allergens.length === 0) return null;

    const withIcon = allergens.filter(allergen => ALLERGEN_ICONS[allergen.code]);
    const overflows = max && withIcon.length > max;
    const visible = overflows ? withIcon.slice(0, max - 1) : withIcon;
    const hidden = overflows ? withIcon.slice(max - 1) : [];

    return (
        <ul className={`allergen-icons allergen-icons--${size}`}>
            {visible.map(allergen => {
                const name = getTranslatedName(allergen.translations, resolvedLocale);

                return (
                    <li key={allergen.id} className="allergen-icons__item" tabIndex={0}>
                        <img src={ALLERGEN_ICONS[allergen.code]} alt={name} className="allergen-icons__icon" />
                        <span className="allergen-icons__tooltip">{name}</span>
                    </li>
                );
            })}

            {/* "+K" chip: the hidden allergens are listed in its tooltip */}
            {hidden.length > 0 && (
                <li className="allergen-icons__item allergen-icons__more" tabIndex={0}>
                    +{hidden.length}
                    <span className="allergen-icons__tooltip">
                        {hidden.map(allergen => getTranslatedName(allergen.translations, resolvedLocale)).join(", ")}
                    </span>
                </li>
            )}
        </ul>
    );
}