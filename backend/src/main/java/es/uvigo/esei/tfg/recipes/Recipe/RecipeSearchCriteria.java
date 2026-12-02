package es.uvigo.esei.tfg.recipes.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Immutable set of filters for the public recipe search ({@code GET /recipes}).
 * All filters are optional and combined with AND; {@code null}/empty means "don't filter".
 *
 * <p>Values are only normalized here (trimmed, upper-cased, duplicates removed); validation
 * against the supported locales and the {@link Recipe.Difficulty} enum is done by the service.</p>
 */
public final class RecipeSearchCriteria {

    private final String locale;
    private final String title;
    private final List<Long> ingredientIds;            // recipe must contain ALL of them
    private final List<String> excludedAllergenCodes;  // recipe must contain NONE of them
    private final Integer maxTotalMinutes;             // preparation + cooking + waiting
    private final List<String> difficulties;           // recipe difficulty must be ANY of them
    private final boolean lunchboxOnly;

    public RecipeSearchCriteria(
        String locale,
        String title,
        List<Long> ingredientIds,
        List<String> excludedAllergenCodes,
        Integer maxTotalMinutes,
        List<String> difficulties,
        Boolean lunchboxOnly
    ) {
        this.locale = locale;
        this.title = (title == null || title.trim().isEmpty()) ? null : title.trim();
        this.ingredientIds = distinct(ingredientIds);
        this.excludedAllergenCodes = upperCaseDistinct(excludedAllergenCodes);
        this.maxTotalMinutes = maxTotalMinutes;
        this.difficulties = upperCaseDistinct(difficulties);
        this.lunchboxOnly = Boolean.TRUE.equals(lunchboxOnly);
    }

    public String getLocale() { return locale; }
    public String getTitle() { return title; }
    public List<Long> getIngredientIds() { return ingredientIds; }
    public List<String> getExcludedAllergenCodes() { return excludedAllergenCodes; }
    public Integer getMaxTotalMinutes() { return maxTotalMinutes; }
    public List<String> getDifficulties() { return difficulties; }
    public boolean isLunchboxOnly() { return lunchboxOnly; }

    /**
     * Returns whether any filter besides the locale is set.
     *
     * @return {@code true} if at least one filter (title, ingredients, allergens, time, difficulty or lunchbox) is set.
     */
    public boolean hasFilters() {
        return title != null
            || !ingredientIds.isEmpty()
            || !excludedAllergenCodes.isEmpty()
            || maxTotalMinutes != null
            || !difficulties.isEmpty()
            || lunchboxOnly;
    }

    private static List<Long> distinct(List<Long> values) {
        if (values == null) return Collections.emptyList();
        final LinkedHashSet<Long> result = new LinkedHashSet<>();
        for (Long value : values) {
            if (value != null) result.add(value);
        }
        return Collections.unmodifiableList(new ArrayList<>(result));
    }

    private static List<String> upperCaseDistinct(List<String> values) {
        if (values == null) return Collections.emptyList();
        final LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) result.add(value.trim().toUpperCase(Locale.ROOT));
        }
        return Collections.unmodifiableList(new ArrayList<>(result));
    }

    @Override
    public String toString() {
        return "RecipeSearchCriteria{" +
            "locale=" + locale +
            ", title=" + title +
            ", ingredientIds=" + ingredientIds +
            ", excludedAllergenCodes=" + excludedAllergenCodes +
            ", maxTotalMinutes=" + maxTotalMinutes +
            ", difficulties=" + difficulties +
            ", lunchboxOnly=" + lunchboxOnly +
        "}";
    }

}