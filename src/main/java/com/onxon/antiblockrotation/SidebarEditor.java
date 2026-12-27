package com.onxon.antiblockrotation;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Rewrites the Donut SMP sidebar while the vanilla sidebar renderer runs.
 * The mixins call begin() at the start of the sidebar render, end() at the
 * finish, and route each objective title and team line through here.
 */
public final class SidebarEditor {
    private static boolean active;
    private static int index;

    private SidebarEditor() {
    }

    public static void begin() {
        active = true;
        index = 0;
    }

    public static void end() {
        active = false;
    }

    /** Replaces the value part of one sidebar line (the number, after any leading symbol). */
    public static MutableText line(MutableText original) {
        if (!active) {
            return original;
        }
        Config config = Config.INSTANCE;
        int i = index++;
        if (!config.enabled) {
            return original;
        }
        String[] lines = config.lines();
        if (i >= lines.length) {
            return original;
        }
        String value = lines[i];
        if (value == null || value.isEmpty()) {
            return original;
        }
        return replaceValue(original, value);
    }

    /** Replaces the sidebar title with the configured name. */
    public static Text title(Text original) {
        if (!active) {
            return original;
        }
        Config config = Config.INSTANCE;
        if (!config.enabled || config.name == null || config.name.isEmpty()) {
            return original;
        }
        return parse(config.name, original.getStyle());
    }

    private static MutableText replaceValue(Text original, String value) {
        String originalString = original.getString();
        int cut = cutPoint(originalString);

        MutableText prefix = Text.empty();
        Style[] firstStyle = new Style[1];
        int[] pos = {0};

        original.visit((style, segment) -> {
            int start = pos[0];
            if (start < cut) {
                int take = Math.min(segment.length(), cut - start);
                if (take > 0) {
                    prefix.append(Text.literal(segment.substring(0, take)).setStyle(style));
                }
                if (take < segment.length() && firstStyle[0] == null) {
                    firstStyle[0] = style;
                }
            } else if (firstStyle[0] == null) {
                firstStyle[0] = style;
            }
            pos[0] = start + segment.length();
            return java.util.Optional.empty();
        }, Style.EMPTY);

        Style valueStyle = firstStyle[0] != null ? firstStyle[0] : Style.EMPTY;
        MutableText result = Text.empty();
        result.append(prefix);
        result.append(parse(value, valueStyle));
        return result;
    }

    /**
     * Index where the editable value starts. If the line has digits, that is the first digit.
     * Otherwise it is after the leading symbol (e.g. "$" or a skull) and the spaces around it,
     * so the symbol stays on screen.
     */
    private static int cutPoint(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                return i;
            }
        }
        int i = 0;
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
        if (i < s.length()) {
            i += Character.charCount(s.codePointAt(i));
        }
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
        return i;
    }

    /** Parses &amp; or section-sign colour/format codes into styled text. */
    public static MutableText parse(String input, Style base) {
        MutableText root = Text.empty();
        Style style = base;
        StringBuilder buf = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if ((c == '&' || c == '\u00A7') && i + 1 < input.length()) {
                Formatting f = Formatting.byCode(Character.toLowerCase(input.charAt(i + 1)));
                if (f != null) {
                    if (buf.length() > 0) {
                        root.append(Text.literal(buf.toString()).setStyle(style));
                        buf.setLength(0);
                    }
                    style = f == Formatting.RESET ? base : style.withFormatting(f);
                    i++;
                    continue;
                }
            }
            buf.append(c);
        }
        if (buf.length() > 0) {
            root.append(Text.literal(buf.toString()).setStyle(style));
        }
        return root;
    }
}
