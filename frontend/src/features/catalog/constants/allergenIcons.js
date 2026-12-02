import celery from "../../../assets/icons/allergens/celery.svg";
import crustaceans from "../../../assets/icons/allergens/crustaceans.svg";
import eggs from "../../../assets/icons/allergens/eggs.svg";
import fish from "../../../assets/icons/allergens/fish.svg";
import gluten from "../../../assets/icons/allergens/gluten.svg";
import lupin from "../../../assets/icons/allergens/lupin.svg";
import milk from "../../../assets/icons/allergens/milk.svg";
import molluscs from "../../../assets/icons/allergens/molluscs.svg";
import mustard from "../../../assets/icons/allergens/mustard.svg";
import nuts from "../../../assets/icons/allergens/nuts.svg";
import peanuts from "../../../assets/icons/allergens/peanuts.svg";
import sesame from "../../../assets/icons/allergens/sesame.svg";
import soybeans from "../../../assets/icons/allergens/soybeans.svg";
import sulphur from "../../../assets/icons/allergens/sulphur.svg";

// Maps the fixed `code` stored in the `allergens` table to its static icon asset.
// Must stay in sync with backend/db/init/03-catalog.sql (`allergens.code`).
export const ALLERGEN_ICONS = {
    CELERY: celery,
    CRUSTACEANS: crustaceans,
    EGGS: eggs,
    FISH: fish,
    GLUTEN: gluten,
    LUPIN: lupin,
    MILK: milk,
    MOLLUSCS: molluscs,
    MUSTARD: mustard,
    NUTS: nuts,
    PEANUTS: peanuts,
    SESAME: sesame,
    SOYBEANS: soybeans,
    SULPHUR: sulphur,
};