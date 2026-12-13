package de.ringsmp.frosch.feature;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

/** Farbverlauf-Generator für Chat-Texte. */
public final class ColorCodes {
    public static final String[] FORMATS = {"&#RRGGBB", "<#RRGGBB>", "&x&R&R&G&G&B&B", "MiniMessage"};
    public static final String[] PRESETS = {"3DDC84", "1E8C4E", "B8F5C8", "7CFC00", "00FF99", "FFFFFF", "FFD700", "FF5555", "55FFFF", "AA55FF"};

    private ColorCodes() {
    }

    public static int parse(String hex, int fallback) {
        if (hex == null) return fallback;
        String h = hex.trim().replace("#", "");
        if (h.length() != 6) return fallback;
        try {
            return Integer.parseInt(h, 16);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static float step(int i, int n) {
        return n <= 1 ? 0f : (float) i / (n - 1);
    }

    public static String build(String text, int from, int to, int format, boolean bold) {
        if (text.isEmpty()) return "";
        if (format == 3) {
            String inner = bold ? "<bold>" + text + "</bold>" : text;
            if (from == to) return "<#" + hex(from) + ">" + inner;
            return "<gradient:#" + hex(from) + ":#" + hex(to) + ">" + inner + "</gradient>";
        }
        StringBuilder sb = new StringBuilder();
        int visible = text.replace(" ", "").length();
        if (from == to) {
            sb.append(code(from, format)).append(bold ? "&l" : "").append(text);
            return sb.toString();
        }
        int idx = 0;
        for (char ch : text.toCharArray()) {
            if (ch == ' ') {
                sb.append(ch);
                continue;
            }
            sb.append(code(lerp(from, to, step(idx++, visible)), format));
            if (bold) sb.append("&l");
            sb.append(ch);
        }
        return sb.toString();
    }

    private static String code(int rgb, int format) {
        String h = hex(rgb);
        return switch (format) {
            case 1 -> "<#" + h + ">";
            case 2 -> {
                StringBuilder sb = new StringBuilder("&x");
                for (char c : h.toCharArray()) sb.append('&').append(c);
                yield sb.toString();
            }
            default -> "&#" + h;
        };
    }

    public static String hex(int rgb) {
        return String.format(Locale.ROOT, "%06X", rgb & 0xFFFFFF);
    }

    public static Component preview(String text, int from, int to, boolean bold) {
        MutableComponent out = Component.empty();
        int visible = Math.max(1, text.replace(" ", "").length());
        int idx = 0;
        for (char ch : text.toCharArray()) {
            int rgb = ch == ' ' ? from : lerp(from, to, step(idx++, visible));
            out.append(Component.literal(String.valueOf(ch)).withStyle(s -> s.withColor(rgb).withBold(bold)));
        }
        return out;
    }
}
