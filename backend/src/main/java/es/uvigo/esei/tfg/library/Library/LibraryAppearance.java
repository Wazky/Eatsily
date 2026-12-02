package es.uvigo.esei.tfg.library.Library;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Allowed appearance keys of a library. Only the keys are stored; the frontend maps each icon
 * key to a Bootstrap icon and each color key to a CSS variable of the palette.
 */
public final class LibraryAppearance {

    public static final Set<String> ICONS = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
        "bookmark", "heart", "star", "basket", "cup", "egg",
        "fire", "clock", "sun", "snow", "calendar", "gift"
    )));

    public static final Set<String> COLORS = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
        "primary", "secondary", "accent", "green", "orange", "red", "blue", "gray"
    )));

    public static final String DEFAULT_ICON = "bookmark";
    public static final String DEFAULT_COLOR = "accent";

    private LibraryAppearance() {}

    public static boolean isValidIcon(String icon) {
        return icon != null && ICONS.contains(icon);
    }

    public static boolean isValidColor(String color) {
        return color != null && COLORS.contains(color);
    }
}